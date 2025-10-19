import Image from 'next/image'
import style from './style.module.css'
const Contact = () => {
  return (
    <>
      <div className={style['contact']}>
        <div className={style['contact_title']}>＼ キャスティングオファーは以下よりお問合せください ／</div>
        <div className={style['contact_sub-title']}>
          クラウドキャスティングでは300を超えるプロダクションと提携し
          <br />
          プロ・フリーランス問わず3万を超えるキャストが登録しており、幅広いキャスティングニーズに対応可能です。
          <br />
          キャスティングをご検討の際はぜひお問合せください。
        </div>
        <div className={style['contact_btn']}>
          <div className={style['contact_btn-item']}>
            <div className={style['contact_btn-item1']}>
              <div className={style['image-style']}><Image src='/images/client/lv-1-icon-mail.png' width='36px' height='36px' alt='icon'/></div>
              <p>
                お問い合わせフォームから
                <br />
                キャスティングオファーする
              </p>
            </div>
            <a href='/contact/' target='_blank'><button>お問い合わせ</button></a>
          </div>
          <div className={style['contact_btn-item']} style={{marginLeft: '30px'}}>
            <div className={style['contact_btn-item1']}>
              <div className={style['image-style']}><Image src='/images/client/lv-1-icon-apply.png' alt='icon' width='36px' height='36px' /></div>
              <p>
                クラウドキャスティングに
                <br />
                ログインしてオファー登録する
              </p>
            </div>
            <a href='/client/login-form' target='_blank'><button>ログイン</button></a>
          </div>
        </div>
        <div className={style['register']}>
          <div className={style['register_text']}>
            たった１分！
            <br />
            クラウドキャスティングに登録する
          </div>
          <a href='/client/public/register' target='_blank'><button>新規登録</button></a>
        </div>
      </div>
    </>
  )
}

export default Contact
