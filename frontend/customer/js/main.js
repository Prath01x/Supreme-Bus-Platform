const API_CONFIG = {
    BASE_URL: '', // später hier API Endpoint einsetzen
    REGISTER_ENDPOINT: '/register',
    LOGIN_ENDPOINT: '/login',
    API_KEY: '', // hier API Key eintragen, wenn vorhanden
};

const STORAGE_KEY='users_v1';
function getUsers(){try{return JSON.parse(localStorage.getItem(STORAGE_KEY)||'{}')}catch(e){return{}}}
function saveUsers(obj){localStorage.setItem(STORAGE_KEY,JSON.stringify(obj))}

async function sha256Hex(str){
    const enc=new TextEncoder().encode(str);
    const hash=await crypto.subtle.digest('SHA-256',enc);
    return Array.from(new Uint8Array(hash)).map(b=>b.toString(16).padStart(2,'0')).join('')
}

const tabLogin=document.getElementById('tab-login');
const tabRegister=document.getElementById('tab-register');
const formLogin=document.getElementById('form-login');
const formRegister=document.getElementById('form-register');
const gotoRegister=document.getElementById('goto-register');
const gotoLogin=document.getElementById('goto-login');
const loginMsg=document.getElementById('login-msg');
const regMsg=document.getElementById('reg-msg');

function showTab(tab){
    if(tab==='login'){
        tabLogin.classList.add('active');tabRegister.classList.remove('active');formLogin.style.display='';formRegister.style.display='none';
    }else{
        tabRegister.classList.add('active');tabLogin.classList.remove('active');formRegister.style.display='';formLogin.style.display='none';
    }
    loginMsg.innerHTML='';regMsg.innerHTML='';
}

tabLogin.addEventListener('click',()=>showTab('login'));
tabRegister.addEventListener('click',()=>showTab('register'));
gotoRegister.addEventListener('click',e=>{e.preventDefault();showTab('register');});
gotoLogin.addEventListener('click',()=>showTab('login'));

function showMsg(container,text,ok=true){container.innerHTML=`<div class="msg ${ok?'ok':'error'}">${text}</div>`}

formRegister.addEventListener('submit',async e=>{
    e.preventDefault();
    const email=document.getElementById('reg-email').value.trim().toLowerCase();
    const pw=document.getElementById('reg-password').value;
    const pw2=document.getElementById('reg-password2').value;
    const name=document.getElementById('reg-name').value.trim();

    if(!email||!pw)return showMsg(regMsg,'Bitte E-Mail und Passwort angeben.',false);
    if(pw.length<6)return showMsg(regMsg,'Passwort muss mindestens 6 Zeichen lang sein.',false);
    if(pw!==pw2)return showMsg(regMsg,'Passwörter stimmen nicht überein.',false);

    const users=getUsers();
    if(users[email])return showMsg(regMsg,'Benutzer existiert bereits.',false);

    const hash=await sha256Hex(pw+email);
    users[email]={name,passwordHash:hash,createdAt:new Date().toISOString()};
    saveUsers(users);
    showMsg(regMsg,'Registrierung erfolgreich! Du kannst dich nun einloggen.');
    formRegister.reset();
    setTimeout(()=>showTab('login'),900);
});

formLogin.addEventListener('submit',async e=>{
    e.preventDefault();
    const email=document.getElementById('login-email').value.trim().toLowerCase();
    const pw=document.getElementById('login-password').value;
    const users=getUsers();
    if(!users[email])return showMsg(loginMsg,'Kein Konto mit dieser E-Mail.',false);
    const hash=await sha256Hex(pw+email);
    if(hash!==users[email].passwordHash)return showMsg(loginMsg,'Falsches Passwort.',false);
    showMsg(loginMsg,`Willkommen zurück${users[email].name?', '+users[email].name:''}!`,true);
    localStorage.setItem('session_user',email);
});
