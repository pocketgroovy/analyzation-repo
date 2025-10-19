import API from './commonRequestServices';
import { getCookie } from 'cookies-next';
import { NextApiRequest, NextApiResponse } from 'next';

const allianceRecource: any = {
  getAlliance: async (authCookie: any, alliance : any) => {
    try {
      const response = await API({
        method: 'GET',
        url: '/alliance/api/detail',
        headers: {
          cookie: authCookie,
          'host': alliance,
          'X-HOST': alliance,
        },
      });

      return response;
    } catch (err) {
      return null;
    }
  },
  isAllianceLogin: async (authCookie: any, subdomain: any) => {
    try {
      const response = await API({
        method: 'GET',
        url: '/api/is-alliance-login',
        headers: {
          cookie: authCookie,
          host: subdomain,
          'X-Host': subdomain,
        },
      })

      return response
    } catch (err) {
      return null
    }
  },
};

export default allianceRecource;
