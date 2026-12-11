import axios from "axios"
import { getToken } from "@/utils/storage.js";
const URL_API = 'http://localhost:21090/api/campus-product-sys/v1.0'
const request = axios.create({
  baseURL: URL_API,
  timeout: 8000
});
request.interceptors.request.use(config => {
  const token = getToken();
  if (token !== null) {
    config.headers["token"] = token;
  }
  return config;
}, error => {
  return Promise.reject(error);
});

request.interceptors.response.use(response => {
  return response;
}, error => {
  if (error.response) {
    console.error('响应错误:', error.response.status, error.response.data);
  } else if (error.request) {
    console.error('请求无响应:', error.message);
  } else {
    console.error('请求配置错误:', error.message);
  }
  return Promise.reject(error);
});

export default request;
