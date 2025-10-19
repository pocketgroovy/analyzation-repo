import Cookies from 'js-cookie'
import API from './commonRequestServices'

const jobWorkingTimeResource = {
    getDetail: async (jobId: any, castId: any) => {
        const xsrfToken = Cookies.get('XSRF-TOKEN') ?? ''
        const sessionToken = Cookies.get('SESSION') ?? ''
        const subdomain = Cookies.get('host') ?? ''

        const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
        try {
            const response = await API({
                method: 'GET',
                url: `/cast/api/operation_detail/${jobId}/${castId}`,
                headers: {
                    cookie: authCookie,
                    host: subdomain,
                    'X-HOST': subdomain,
                },
            })
            return response
        } catch (err) {
            return null
        }
    },
}

export default jobWorkingTimeResource
