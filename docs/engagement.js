import {initializeApp} from 'https://www.gstatic.com/firebasejs/11.10.0/firebase-app.js';
import {getAuth,signInAnonymously,onAuthStateChanged,setPersistence,browserLocalPersistence} from 'https://www.gstatic.com/firebasejs/11.10.0/firebase-auth.js';
import {getFirestore,doc,onSnapshot,runTransaction,serverTimestamp} from 'https://www.gstatic.com/firebasejs/11.10.0/firebase-firestore.js';
const app=initializeApp({apiKey:'AIzaSyDOp9jSxTOhLoJdxlRulzEWdlcZfNfGQAY',authDomain:'lingo-ai-stats.firebaseapp.com',projectId:'lingo-ai-stats',appId:'1:426773293053:web:0d9b452454cbabe0c01b94'});
const db=getFirestore(app),auth=getAuth(app),stats=doc(db,'stats','lingo-android');
const $=id=>document.getElementById(id),button=$('lingo-heart'),status=$('lingo-status');
let liked=false,busy=false,ready=false;
function paint(){button.disabled=!ready||busy;button.setAttribute('aria-pressed',String(liked));$('lingo-heart-icon').textContent=liked?'♥':'♡';$('lingo-heart-label').textContent=liked?'شكرًا لدعمك':'أحببت المشروع';}
function error(e){console.error('Lingo engagement',e.code||e.message);status.textContent='تعذر الاتصال بخدمة التفاعل. حاول تحديث الصفحة.';}
onSnapshot(stats,s=>{if(!s.exists()){status.textContent='العدادات غير مهيأة';return;}for(const k of ['views','likes']){$('lingo-'+k).textContent=Number.isSafeInteger(s.data()[k])?s.data()[k].toLocaleString('en-US'):'—';}},error);
async function boot(){
await auth.authStateReady();
await setPersistence(auth,browserLocalPersistence);
const user=await new Promise((resolve,reject)=>{const off=onAuthStateChanged(auth,u=>{off();resolve(u);},reject);});const u=user||(await signInAnonymously(auth)).user;const visit=doc(db,'visitors',u.uid),heart=doc(db,'likes',u.uid);
await runTransaction(db,async t=>{const v=await t.get(visit),s=await t.get(stats);if(!s.exists())throw Error('missing stats');if(!v.exists()){t.set(visit,{createdAt:serverTimestamp()});t.update(stats,{views:s.data().views+1});}});
onSnapshot(heart,s=>{liked=s.exists();ready=true;paint();status.textContent='';},error);
button.addEventListener('click',async()=>{if(busy||!ready)return;busy=true;paint();try{const desired=!liked;await runTransaction(db,async t=>{const h=await t.get(heart),s=await t.get(stats);if(h.exists()===desired)return;if(desired)t.set(heart,{createdAt:serverTimestamp()});else t.delete(heart);t.update(stats,{likes:s.data().likes+(desired?1:-1)});});liked=desired;status.textContent='';}catch(e){error(e);}finally{busy=false;paint();}});
}boot().catch(error);
