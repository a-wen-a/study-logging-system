/**
 * 公共请求封装
 * - 统一处理 JSON 序列化 / 反序列化
 * - 登录后把 token 存到 localStorage，后续请求自动带上 `token` 请求头
 * - 遇到 401 自动清除 token 并跳回登录页
 * - 后端统一返回 { code, message, data }，只有 code === 200 才算成功
 */
(function (global) {
  var TOKEN_KEY = 'token';

  function getToken() { return localStorage.getItem(TOKEN_KEY); }
  function setToken(token) { localStorage.setItem(TOKEN_KEY, token); }
  function clearToken() { localStorage.removeItem(TOKEN_KEY); }

  function isAuthPage() {
    return /login\.html|register\.html/.test(location.pathname);
  }

  async function request(path, options) {
    options = options || {};
    var method = options.method || 'GET';
    var body = options.body;
    var auth = options.auth === true;

    var headers = {};
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (auth) {
      var token = getToken();
      if (token) headers['token'] = token;
    }

    var res;
    try {
      res = await fetch(path, {
        method: method,
        headers: headers,
        body: body !== undefined ? JSON.stringify(body) : undefined,
        credentials: 'same-origin'
      });
    } catch (e) {
      throw new Error('网络请求失败：' + e.message);
    }

    // 拦截器返回 401 时响应体是空的，这里统一处理
    if (res.status === 401) {
      clearToken();
      if (!isAuthPage()) {
        location.replace('login.html');
      }
      throw new Error('未登录或登录已过期，请重新登录');
    }

    var text = await res.text();
    var data = null;
    if (text) {
      try { data = JSON.parse(text); } catch (e) { data = text; }
    }

    if (!res.ok) {
      var msg = (data && typeof data === 'object' && data.message)
        ? data.message
        : ('请求失败（HTTP ' + res.status + '）');
      throw new Error(msg);
    }

    // 后端业务错误也可能以 HTTP 200 返回，需要看 code
    if (data && typeof data === 'object' && 'code' in data && data.code !== 200) {
      throw new Error(data.message || '操作失败');
    }

    return data;
  }

  global.API = {
    get: function (path) { return request(path, { method: 'GET', auth: true }); },
    post: function (path, body, auth) { return request(path, { method: 'POST', body: body, auth: auth !== false }); },
    put: function (path, body) { return request(path, { method: 'PUT', body: body, auth: true }); },
    del: function (path) { return request(path, { method: 'DELETE', auth: true }); },
    getToken: getToken,
    setToken: setToken,
    clearToken: clearToken
  };
})(window);
