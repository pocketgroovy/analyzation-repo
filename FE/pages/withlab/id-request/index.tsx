import style from './style.module.css'
import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'
import { useCookies } from 'react-cookie'
import FormRequest from '~/id-request/form-request'

const Page = () => {
  const [cookies, setCookie, removeToken] = useCookies()
  const router = useRouter()
  const [mailWithLab, setMailWithLab] = useState(cookies.MailWithLab || '')
  const [mailCloudCasting, setMailCloudCasting] = useState(cookies.MailCloudCasting || '')
  const [profileCode, setProfileCode] = useState(cookies.ProfileCode || '')
  const [surname, setSurname] = useState(cookies.LastName || '')
  const [name, setName] = useState(cookies.FirstName || '')
  const [disabled, setDisabled] = useState(true)

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleChange = (str: any) => {
    if (str[str.length - 1] === ' ' && str[str.length - 2] === ' ') {
      str = str.trim()
    }
    return str
  }

  const validateEmail = (email: string) => {
    const emailRegex = /^[\w-\.\+]+@([\w-]+\.)+[\w-]{2,4}$/
    if (emailRegex.test(email)) {
      return true
    }
    return false
  }

  const checkDisable = () => {
    if (
      !validateEmail(mailWithLab) ||
      !validateEmail(mailCloudCasting) ||
      profileCode.length == 0 ||
      profileCode == ' ' ||
      surname.length == 0 ||
      surname == ' ' ||
      name.length == 0 ||
      name == ' '
    ) {
      return true
    }
    return false
  }

  const handleSubmit = () => {
    setCookie('MailWithLab', mailWithLab, { path: '/' })
    setCookie('MailCloudCasting', mailCloudCasting, { path: '/' })
    setCookie('ProfileCode', profileCode, { path: '/' })
    setCookie('LastName', surname, { path: '/' })
    setCookie('FirstName', name, { path: '/' })
    setCookie('isScroll', 'true', { path: '/' })

    changePage('/withlab/id-request/confirm')
  }

  useEffect(() => {
    setDisabled(checkDisable())
  }, [mailWithLab, mailCloudCasting, profileCode, surname, name])

  useEffect(() => {
    {cookies.isScroll == 'true' && window.scrollTo({
      top: 1000,
    });}
  }, [])
  return (
    <div style={{ backgroundColor: '#f7f7fb' }}>
      <div className={style['container']}>
        <FormRequest text={'withLab'} />
        <div className={style['form-IDRegister']}>
          <div className={style['form-IDRegister_title']}>ID連携を申請する</div>
          <p className={style['form-IDRegister_noteRed']}>
            連携の承認には対応までお時間がかかる場合がございます。予めご了承ください。
          </p>
          <p className={style['form-IDRegister_note1']}>
            ※メールアドレス・プロフィールコードはお間違いのないよう十分お確かめの上ご入力ください。
          </p>
          <div>
            <p className={style['form-IDRegister_titleInput']}>withLabに登録しているメールアドレス</p>
            <input
              placeholder="withlab@mail.com"
              type="email"
              value={mailWithLab}
              onChange={(e) => {
                setMailWithLab(handleChange(e.target.value))
              }}
            />
            <p className={style['form-IDRegister_note']}>※ログインする際のメールアドレスをご記入ください</p>
          </div>
          <div>
            <p className={style['form-IDRegister_titleInput']}>クラウドキャスティングに登録しているメールアドレス</p>
            <input
              placeholder="cloudcasting@mail.com"
              type="email"
              value={mailCloudCasting}
              onChange={(e) => {
                setMailCloudCasting(handleChange(e.target.value))
              }}
            />
            <p className={style['form-IDRegister_note']}>※ログインする際のメールアドレスをご記入ください</p>
          </div>
          <div>
            <p className={style['form-IDRegister_titleInput']}>クラウドキャスティングのプロフィールコード</p>
            <input
              placeholder="1234567"
              type="text"
              value={profileCode}
              onChange={(e) => {
                setProfileCode(handleChange(e.target.value))
              }}
            />
            <p className={style['form-IDRegister_note']}>
              ※プロフィールコードの確認方法は<a href='https://cast-guide.cloudcasting.jp/info/profile_code/' rel="noreferrer" target='_blank'>こちら</a>
            </p>
          </div>
          <div>
            <p className={style['form-IDRegister_titleInput']}>クラウドキャスティングに登録されているお名前</p>
            <p className={style['form-IDRegister_titleInput']}>姓</p>
            <input
              type="text"
              placeholder="姓"
              value={surname}
              onChange={(e) => {
                setSurname(handleChange(e.target.value))
              }}
            />
          </div>
          <div>
            <p className={style['form-IDRegister_titleInput']}>名</p>
            <input
              type="text"
              placeholder="名"
              value={name}
              onChange={(e) => {
                setName(handleChange(e.target.value))
              }}
            />
          </div>
          <div className={style['btn-confirm']}>
            <button className={disabled ? style['disabled'] : ''} onClick={handleSubmit}>
              入力内容を確認する
            </button>
          </div>
        </div>
      </div>
      <div className={style['copy-right']}>© BIJIN&Co.</div>
    </div>
  )
}

export default Page
