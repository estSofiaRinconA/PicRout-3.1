package com.picrout.app.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
val Primary=Color(0xFF0F766E);val Secondary=Color(0xFF14B8A6);val Deep=Color(0xFF134E4A);val Mint=Color(0xFFCCFBF1);val Background=Color(0xFFF4F8F7);val Points=Color(0xFFEAB308);val Streak=Color(0xFFF97316);val Ai=Color(0xFF8B5CF6);val Ink=Color(0xFF16302E);val Muted=Color(0xFF64748B);val Error=Color(0xFFDC2626)
@Composable fun PicRoutTheme(content:@Composable ()->Unit){MaterialTheme(colorScheme=lightColorScheme(primary=Primary,onPrimary=Color.White,secondary=Deep,onSecondary=Color.White,primaryContainer=Mint,onPrimaryContainer=Deep,background=Background,onBackground=Ink,surface=Color.White,onSurface=Ink,onSurfaceVariant=Muted,error=Error),shapes=Shapes(small=RoundedCornerShape(8.dp),medium=RoundedCornerShape(12.dp),large=RoundedCornerShape(16.dp)),content=content)}
