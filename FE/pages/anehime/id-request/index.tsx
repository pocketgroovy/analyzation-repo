import style from '../../withlab/id-request/style.module.css'
import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'
import { useCookies } from 'react-cookie'
import FormRequest from '~/id-request/form-request'

const PageAnehime = () => {
  const [cookies, setCookie, removeToken] = useCookies()
  const router = useRouter()
  const [anehimeMail, setAnehimeMail] = useState(cookies.anehimeMail || '')
  const [ccMail, setCcMail] = useState(cookies.ccMail || '')
  const [profileCodeAnehime, setProfileCodeAnehime] = useState(cookies.profileCodeAnehime || '')
  const [lastNameAnehime, setLastNameAnehime] = useState(cookies.lastNameAnehime || '')
  const [firstNameAnehime, setFirstNameAnehime] = useState(cookies.firstNameAnehime || '')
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
      !validateEmail(anehimeMail) ||
      !validateEmail(ccMail) ||
      profileCodeAnehime.length == 0 ||
      profileCodeAnehime == ' ' ||
      lastNameAnehime.length == 0 ||
      lastNameAnehime == ' ' ||
      firstNameAnehime.length == 0 ||
      firstNameAnehime == ' '
    ) {
      return true
    }
    return false
  }

  const handleSubmit = () => {
    setCookie('anehimeMail', anehimeMail, { path: '/' })
    setCookie('ccMail', ccMail, { path: '/' })
    setCookie('profileCodeAnehime', profileCodeAnehime, { path: '/' })
    setCookie('firstNameAnehime', firstNameAnehime, { path: '/' })
    setCookie('lastNameAnehime', lastNameAnehime, { path: '/' })
    setCookie('isScrollAnehime', 'true', { path: '/' })

    changePage('/anehime/id-request/confirm')
  }

  useEffect(() => {
    setDisabled(checkDisable())
  }, [anehimeMail, ccMail, profileCodeAnehime, firstNameAnehime, lastNameAnehime])

  useEffect(() => {
    {
      cookies.isScrollAnehime == 'true' &&
        window.scrollTo({
          top: 1000,
        })
    }
  }, [])
  return (
    <div style={{ backgroundColor: '#f7f7fb' }}>
      <div className={style['container']}>
        <FormRequest text={'Aneひめ'} />
        <div className={style['form-IDRegister']}>
          <div className={style['form-IDRegister_title']}>ID連携を申請する</div>
          <p className={style['form-IDRegister_noteRed']}>
            連携の承認には対応までお時間がかかる場合がございます。予めご了承ください。
          </p>
          <p className={style['form-IDRegister_note1']}>
            ※メールアドレス・プロフィールコードはお間違いのないよう十分お確かめの上ご入力ください。
          </p>
          <div>
            <p className={style['form-IDRegister_titleInput']}>Aneひめに登録しているメールアドレス</p>
            <input
              placeholder="anehime@mail.com"
              type="email"
              value={anehimeMail}
              onChange={(e) => {
                setAnehimeMail(handleChange(e.target.value))
              }}
            />
            <p className={style['form-IDRegister_note']}>※ログインする際のメールアドレスをご記入ください</p>
          </div>
          <div>
            <p className={style['form-IDRegister_titleInput']}>クラウドキャスティングに登録しているメールアドレス</p>
            <input
              placeholder="cloudcasting@mail.com"
              type="email"
              value={ccMail}
              onChange={(e) => {
                setCcMail(handleChange(e.target.value))
              }}
            />
            <p className={style['form-IDRegister_note']}>※ログインする際のメールアドレスをご記入ください</p>
          </div>
          <div>
            <p className={style['form-IDRegister_titleInput']}>クラウドキャスティングのプロフィールコード</p>
            <input
              placeholder="1234567"
              type="text"
              value={profileCodeAnehime}
              onChange={(e) => {
                setProfileCodeAnehime(handleChange(e.target.value))
              }}
            />
            <p className={style['form-IDRegister_note']}>
              ※プロフィールコードの確認方法は
              <a href="https://cast-guide.cloudcasting.jp/info/profile_code/" rel="noreferrer" target="_blank">
                こちら
              </a>
            </p>
          </div>
          <div>
            <p className={style['form-IDRegister_titleInput']}>クラウドキャスティングに登録されているお名前</p>
            <p className={style['form-IDRegister_titleInput']}>姓</p>
            <input
              type="text"
              placeholder="姓"
              value={lastNameAnehime}
              onChange={(e) => {
                setLastNameAnehime(handleChange(e.target.value))
              }}
            />
          </div>
          <div>
            <p className={style['form-IDRegister_titleInput']}>名</p>
            <input
              type="text"
              placeholder="名"
              value={firstNameAnehime}
              onChange={(e) => {
                setFirstNameAnehime(handleChange(e.target.value))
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

export default PageAnehime
