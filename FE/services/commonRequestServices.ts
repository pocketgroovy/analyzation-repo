import axios from 'axios'

const instance = axios.create({
  // baseURL: 'http://172.16.10.102:8080/',
  baseURL: process.env.BACKEND_API_URL,
  // baseURL: 'http://localhost:8080/',
  responseType: 'json',
})

export default instance
