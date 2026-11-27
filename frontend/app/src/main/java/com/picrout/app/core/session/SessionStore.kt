package com.picrout.app.core.session
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.picrout.app.core.network.Session
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SessionStore(context: Context) {
    private val prefs=context.getSharedPreferences("picrout_session",Context.MODE_PRIVATE)
    private val alias="picrout_session_aes_v1"
    private fun key(): SecretKey {
        val ks=KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(alias,null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build())
        }.generateKey()
    }
    fun save(s: Session) {
        val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key())
        val text=JSONObject().put("access",s.access).put("refresh",s.refresh).toString()
        check(prefs.edit().putString("data",Base64.encodeToString(c.iv+c.doFinal(text.toByteArray(Charsets.UTF_8)),Base64.NO_WRAP)).commit())
    }
    fun read(): Session? = try {
        val raw=prefs.getString("data",null)
        if(raw==null) null else {
            val b=Base64.decode(raw,Base64.NO_WRAP);val c=Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,b.copyOfRange(0,12)))
            val j=JSONObject(String(c.doFinal(b.copyOfRange(12,b.size)),Charsets.UTF_8));Session(j.getString("access"),j.getString("refresh"))
        }
    } catch(e: Exception) { clear();null }
    fun clear(){prefs.edit().clear().commit()}
}
