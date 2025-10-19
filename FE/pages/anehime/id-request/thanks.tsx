import { useRouter } from 'next/router'
import { useCookies } from 'react-cookie'
import ThanksComponent from '~/id-request/thanks'

const Thanks = () => {
  const router = useRouter()
  const [cookie, setCookie, removeCookie] = useCookies()
  const changePage = (url: string) => {
    router.push(url)
  }
  const handleSubmit = () => {
    removeCookie('anehimeMail', { path: '/' })
    removeCookie('ccMail', { path: '/' })
    removeCookie('profileCodeAnehime', { path: '/' })
    removeCookie('firstNameAnehime', { path: '/' })
    removeCookie('lastNameAnehime', { path: '/' })
    removeCookie('isScrollAnehime', { path: '/' })

    changePage('https://cocreco.kodansha.co.jp/member/mypage')
  }
  return <ThanksComponent handleSubmit={handleSubmit} text={'Aneひめ'} />
}

export default Thanks
