import { useRouter } from 'next/router'
import withLabResource from 'services/withLabResource'
import { useCookies } from 'react-cookie';
import ConfirmFormRequest from '~/id-request/confirm';
import { useState } from 'react';
import LoadingWave from '~/common/Loading/LoadingWave';

const Confirm = () => {
  const router = useRouter()
  const [cookies, setCookie, removeToken] = useCookies();
  const [showLoading, setShowLoading] = useState(false)
  
  const handleSubmit = async () => {
    setShowLoading(true)
    const result = await withLabResource.getRegistrationWithLab(cookies.MailWithLab, cookies.MailCloudCasting, cookies.ProfileCode, cookies.FirstName, cookies.LastName)
    setShowLoading(false)
    if(result.status == 200) {
    changePage('/withlab/id-request/thanks')
    } else {
      changePage('/error')
    }
  }
  const changePage = (url: string) => {
    router.push(url)
  }
  return (
    <>
      <ConfirmFormRequest text={'withLab'} data={cookies} handleSubmit={handleSubmit} />
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default Confirm
