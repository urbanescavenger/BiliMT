/* P11-101 / P11-377:WebView 内 YouTube s/n decipher 驱动。
 * 依赖加载顺序(Kotlin 侧依次 eval):yt.solver.lib.min.js → yt_solver_require.js
 *   → yt.solver.core.min.js → 本驱动。
 * 资产来自 yt-dlp/ejs 0.9.0 官方 release(Unlicense，含 tcl/plasma player 变体支持)；
 * 新版 core 是 CommonJS 风格导出({ default: main })，并需要 require('meriyah'/'astring')。
 * 协议:__ytSolveRun(url, n[], sig[]) 内部 fetch base.js(同源 www.youtube.com)→
 *   jsc({type:'player',player,requests}) → __ytSolveResult(Kotlin 轮询)。 */
window.__ytSolveResult = null;
window.__ytSolveRun = async function (playerJsUrl, nChallenges, sigChallenges) {
  try {
    const solver = typeof jsc === 'function' ? jsc : (jsc && jsc.default);
    if (typeof solver !== 'function') {
      window.__ytSolveResult = JSON.stringify({ type: 'error', error: 'solver core not loaded' });
      return;
    }
    const resp = await fetch(playerJsUrl, { credentials: 'omit' });
    if (!resp.ok) {
      window.__ytSolveResult = JSON.stringify({ type: 'error', error: 'base.js HTTP ' + resp.status });
      return;
    }
    const playerJs = await resp.text();
    const out = solver({
      type: 'player',
      player: playerJs,
      requests: [
        { type: 'n', challenges: nChallenges || [] },
        { type: 'sig', challenges: sigChallenges || [] },
      ],
    });
    window.__ytSolveResult = JSON.stringify(out);
  } catch (e) {
    window.__ytSolveResult = JSON.stringify({ type: 'error', error: String((e && e.message) || e) });
  }
};
window.__ytSolveLoaded = true;