// wumi 前端统一 API 封装
const API_BASE = 'http://localhost:8080/api';
const TOKEN_KEY = 'wumi_token';

function getToken() {
  return sessionStorage.getItem(TOKEN_KEY) || localStorage.getItem(TOKEN_KEY) || '';
}

function setToken(token, remember = false) {
  clearToken();
  (remember ? localStorage : sessionStorage).setItem(TOKEN_KEY, token);
}

function clearToken() {
  sessionStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(TOKEN_KEY);
}

/**
 * 统一请求
 * @param {string} path  接口路径，如 '/auth/login'
 * @param {object} opts  { method, body, params, formData }
 * @returns {Promise}    成功 resolve 为 data 字段
 */
async function api(path, opts = {}) {
  const method = opts.method || 'GET';
  const headers = {};
  const token = getToken();
  if (token) headers['Authorization'] = 'Bearer ' + token;

  let url = API_BASE + path;
  if (opts.params) {
    const qs = new URLSearchParams(opts.params).toString();
    if (qs) url += '?' + qs;
  }

  let payload;
  if (opts.formData) {
    payload = opts.formData; // FormData 不手动设 Content-Type
  } else if (opts.body !== undefined) {
    headers['Content-Type'] = 'application/json';
    payload = JSON.stringify(opts.body);
  }

  const resp = await fetch(url, { method, headers, body: payload });
  const json = await resp.json();

  if (json.code === 0) {
    if (json.message === '未登录或登录已过期') {
      clearToken();
      location.href = 'login.html';
      throw new Error('未登录或登录已过期');
    }
    throw new Error(json.message || '请求失败');
  }
  return json.data;
}
