/* P11-377: yt-dlp/ejs 0.9.0 browser bundle require shim.
 * lib.min.js 先加载并把 meriyah/astring 挂在 window.lib.lib; core.min.js 通过
 * __require("meriyah"/"astring") 取依赖。WebView 里没有 Node require,这里提供最小实现。 */
window.require = function (name) {
  if (name === 'meriyah') return window.lib.lib.meriyah;
  if (name === 'astring') return window.lib.lib.astring;
  throw new Error('yt solver module not found: ' + name);
};
var require = window.require;
