import { useRouter } from 'next/router'
import { useCookies } from 'react-cookie';
import ThanksComponent from '~/id-request/thanks';

const Thanks = () => {
  const router = useRouter()
  const [cookie, setCookie, removeCookie] = useCookies();
  const changePage = (url: string) => {
    router.push(url)
  }
  const handleSubmit = () => {
    removeCookie('MailWithLab',{path:'/'});
    removeCookie('MailCloudCasting',{path:'/'});
    removeCookie('ProfileCode',{path:'/'});
    removeCookie('FirstName',{path:'/'});
    removeCookie('LastName',{path:'/'});
    removeCookie('isScroll',{path:'/'});

    changePage('https://withonline.jp/mypage')
  }
  return (
    <ThanksComponent handleSubmit={handleSubmit} text={'withLab'} />
  )
}

export default Thanks
