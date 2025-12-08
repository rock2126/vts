import axios from 'axios'

import { getEnv } from '@/env'

const myrequest = axios.create({
  timeout: 10000 // 请求超时时间
})

// request拦截器
myrequest.interceptors.request.use(
  function (config) {
    const env = getEnv()
    const authorization = env?.authorization
    const token = env?.token
    const headers: any = {
      ...config.headers
    }

    // 客户端授权
    if (authorization) {
      headers['Authorization'] = authorization
    }

    if (token) {
      headers['Blade-auth'] = `bearer ${token}`
    }

    return { ...config, interceptors: true, headers }
  },
  function (error) {
    // 对请求错误做些什么
    return Promise.reject(error)
  }
)

// response 拦截器
myrequest.interceptors.response.use(
  function (response) {
    // 对响应数据做点什么
    return response.data
  },
  function (error) {
    // 对响应错误做点什么
    console.log(error)
    return Promise.reject(error)
  }
)

export default myrequest
