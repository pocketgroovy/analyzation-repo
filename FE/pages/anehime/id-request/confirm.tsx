import { useRouter } from 'next/router'
import { useState } from 'react'
import { useCookies } from 'react-cookie'
import withLabResource from 'services/withLabResource'
import LoadingWave from '~/common/Loading/LoadingWave'
import ConfirmFormRequest from '~/id-request/confirm'

const AnehimeConfirm = () => {
  const router = useRouter()
  const [cookies, setCookie, removeToken] = useCookies()
  const [showLoading, setShowLoading] = useState(false)

  const handleSubmit = async () => {
    setShowLoading(true)
    const result = await withLabResource.getRegistrationAnehime(
      cookies.anehimeMail,
      cookies.ccMail,
      cookies.profileCodeAnehime,
      cookies.firstNameAnehime,
      cookies.lastNameAnehime
    )
    setShowLoading(false)
    if (result?.status == 200) {
      changePage('/anehime/id-request/thanks')
    } else {
      alert('エラーが発生しました')
    }
  }
  const changePage = (url: string) => {
    router.push(url)
  }
  return (
    <>
      <ConfirmFormRequest text={'Aneひめ'} data={cookies} handleSubmit={handleSubmit} />
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default AnehimeConfirm
