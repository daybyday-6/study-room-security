// 从真实运行的系统逐页截图（Edge DevTools Protocol，Node 22 内置 WebSocket/fetch）
import { spawn } from 'node:child_process';
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';

const EDGE = 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe';
const PORT = 9231;
const PROFILE = 'E:/校园自习室预约系统/论文-图临时';
const OUT = 'E:/校园自习室预约系统/毕业论文/shots-raw';
const BASE = 'http://localhost:8080';
fs.mkdirSync(OUT, { recursive: true });

const sleep = ms => new Promise(r => setTimeout(r, ms));
const httpGet = p => new Promise((resolve, reject) => {
  http.get({ host: '127.0.0.1', port: PORT, path: p }, res => {
    let d = ''; res.on('data', c => d += c); res.on('end', () => resolve(d));
  }).on('error', reject);
});

// 1. 真实登录拿 token
const loginRes = await fetch(BASE + '/api/auth/login', {
  method: 'POST', headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username: 'admin', password: '123456' })
}).then(r => r.json());
if (loginRes.code !== 0) throw new Error('login failed: ' + JSON.stringify(loginRes));
const TOKEN = loginRes.data.token;
const USER = JSON.stringify(loginRes.data.user);
console.log('真实登录成功，token 长度:', TOKEN.length);

const edge = spawn(EDGE, [
  '--headless=new', '--disable-gpu', '--no-sandbox', '--hide-scrollbars',
  `--remote-debugging-port=${PORT}`, `--user-data-dir=${PROFILE}`,
  '--window-size=1440,900', 'about:blank'
], { stdio: 'ignore' });

let ws;
try {
  let tabs;
  for (let i = 0; i < 60; i++) {
    try { tabs = JSON.parse(await httpGet('/json/list')); if (tabs.length && tabs[0].webSocketDebuggerUrl) break; } catch (e) {}
    await sleep(250);
  }
  if (!tabs || !tabs.length) throw new Error('CDP 端口未就绪');

  ws = new WebSocket(tabs.find(t => t.type === 'page').webSocketDebuggerUrl);
  await new Promise((res, rej) => { ws.onopen = res; ws.onerror = rej; });
  let id = 0;
  const pending = new Map();
  ws.onmessage = ev => {
    const msg = JSON.parse(ev.data);
    if (msg.id && pending.has(msg.id)) { pending.get(msg.id)(msg); pending.delete(msg.id); }
  };
  const cmd = (method, params = {}) => new Promise((resolve, reject) => {
    const myId = ++id;
    const timer = setTimeout(() => { pending.delete(myId); reject(new Error('timeout:' + method)); }, 15000);
    pending.set(myId, msg => { clearTimeout(timer); resolve(msg); });
    ws.send(JSON.stringify({ id: myId, method, params }));
  });
  const evaluate = async expression => {
    const r = await cmd('Runtime.evaluate', { expression, returnByValue: true, awaitPromise: true });
    if (r.result?.exceptionDetails) throw new Error('eval exception: ' + JSON.stringify(r.result.exceptionDetails));
    return r.result?.result?.value;
  };

  // 2. 打开登录页（先清除登录态截取登录页，再注入登录态）
  await cmd('Page.navigate', { url: BASE + '/login' });
  await sleep(2500);
  await evaluate(`localStorage.clear(); location.reload(); 'ok'`);
  await sleep(3000);
  {
    const shot0 = await cmd('Page.captureScreenshot', { format: 'png', captureBeyondViewport: false });
    if (shot0.result?.data) { fs.writeFileSync(path.join(OUT, 'login.png'), Buffer.from(shot0.result.data, 'base64')); console.log('[OK] login.png', fs.statSync(path.join(OUT,'login.png')).size + 'B'); }
  }
  await cmd('Page.navigate', { url: BASE + '/login' });
  await sleep(3000);
  await evaluate(`localStorage.setItem('token', ${JSON.stringify(TOKEN)}); localStorage.setItem('user', ${JSON.stringify(USER)}); 'ok'`);
  console.log('登录态已注入');

  // 3. 逐页导航截图
  const pages = [
    ['dashboard', '/dashboard', 3500],
    ['security', '/security', 3500],
    ['audit', '/audit', 3500],
    ['profile', '/profile', 3000]
  ];
  for (const [name, route, wait] of pages) {
    await cmd('Page.navigate', { url: BASE + route });
    await sleep(wait);
    const shot = await cmd('Page.captureScreenshot', { format: 'png', captureBeyondViewport: false });
    if (shot.result?.data) {
      const file = path.join(OUT, name + '.png');
      fs.writeFileSync(file, Buffer.from(shot.result.data, 'base64'));
      const txt = await evaluate('document.body.innerText.slice(0,120)').catch(() => '');
      console.log(`[OK] ${name}.png ${fs.statSync(file).size}B | ${txt.replace(/\n/g, ' ').slice(0, 60)}`);
    } else {
      console.log(`[FAIL] ${name}:`, JSON.stringify(shot).slice(0, 200));
    }
  }
} catch (e) {
  console.error('ERROR:', e.stack || e.message);
} finally {
  if (ws) try { ws.close(); } catch (e) {}
  try { edge.kill('SIGKILL'); } catch (e) {}
  // 强制清理 Edge 子进程，避免残留
  try { spawn('taskkill', ['/PID', String(edge.pid), '/T', '/F'], { stdio: 'ignore' }); } catch (e) {}
  setTimeout(() => process.exit(0), 300);
}
