import axios from 'axios';

export function requestGetDemoData() {
  return axios.request({
    method: 'get',
    url: 'http://18.142.76.170:8081/profile/api/MTE0MzM09a3',
  });
}
