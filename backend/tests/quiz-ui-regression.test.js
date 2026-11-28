import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const ui=readFileSync(new URL('../../frontend/app/src/main/java/com/picrout/app/ui/routines/VerificationScreen.kt',import.meta.url),'utf8');
const sql=readFileSync(new URL('../supabase/migrations/008_fix_verification_claim.sql',import.meta.url),'utf8');
test('quiz: primera generacion automatica y sin boton Generar cuestionario',()=>{assert.match(ui,/firstQuiz&&!autoRequested&&!vm.busy/);assert.doesNotMatch(ui,/Text\("Generar cuestionario"\)/);});
test('quiz: reintento nuevo solo tras rechazo o fallo inicial; recuperacion tecnica separada',()=>{assert.match(ui,/v.status=="rejected"&&v.round<5/);assert.match(ui,/vm.retryEvidence\(\)/);assert.match(ui,/remember\(v.id,v.round\)/);});
test('migracion 008 califica uploaded y mantiene limite de rondas',()=>{assert.match(sql,/and f.uploaded\)/);assert.match(sql,/v.round>=5/);assert.match(sql,/now\(\)>=o.evidence_deadline_at/);});
