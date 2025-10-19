import { useDataParent } from 'hooks/useDataParent'
import Image from 'next/image'
import Link from 'next/link'
import Notes from '../common/Notes'
import style from './style.module.css'

const SimulatorTop = () => {
  const [dataParent, handleSubmit] = useDataParent()
  const isAccept = dataParent?.isAcceptNote || false
 
  return (
    <>
      <div className={style['calculator_banner']}>
        <Image
          className={style['calculator_banner-image']}
          height="120px"
          width="180px"
          src="/images/client/img-top-01-copy.png"
          alt="banner"
          unoptimized={true}
        />
        <div className={style['calculator_banner-text']}>
          <p className={style['calculator_banner-text1']}>キャスティング報酬</p>
          <p className={style['calculator_banner-text1']}>シミュレーター</p>
          <p className={style['calculator_banner-text3']}>カンタン、オファー時の金額目安をシミュレーション</p>
        </div>
      </div>
      <div className={style['calculator_action']}>
        <div className={style['calculator_action-text']}>
          <div className={style['radiosq__row']}>
            <input
              type="checkbox"
              id="guide0"
              checked={isAccept}
              onChange={() => {
                handleSubmit({ isAcceptNote: !isAccept })
              }}
            />
            <label htmlFor="guide0" className={style['radiosq__row__item']}>
              注意事項に同意して利用する
            </label>
          </div>
        </div>
        <Link href="/simulator/simulator_1">
          <a className={[style['calculator_button'], isAccept ? '' : style['disabled']].join(' ')}>開始する</a>
        </Link>
      </div>
      <div className={style['calculator_step']}>
        <div className={style['calculator_step-area']}>
          <p className={style['calculator_step-question']}>あのタレントのオファーはいくらかかるんだろう？</p>
          <p className={style['calculator_step-text']}>
            オファーをしたい「タレントや専門家、グループなどの名前」と「依頼内容」から <br />
            キャスティング時に提示する報酬の目安金額を算出することができます。
            <br />
            必須情報を入力フォームに従って入力してください。
          </p>
          <div className={style['calculator_stepArea']}>
            <img src="/images/client/img-step-1.png" />
            <img className={[style['icon_arrow'], style['pc']].join(' ')} src="/images/client/tri_toright_green.png" />
            <img className={[style['icon_arrow'], style['sp']].join(' ')} style={{margin: '30px auto'}} src="/images/client/tri_toright_green.png" />

            <img src="/images/client/img-step-2.png" />
            <img className={[style['icon_arrow'], style['pc']].join(' ')} src="/images/client/tri_toright_green.png" />
            <img className={[style['icon_arrow'], style['sp']].join(' ')} style={{margin: '30px auto'}} src="/images/client/tri_toright_green.png" />

            <img src="/images/client/img-step-3.png" />
          </div>
          <div className={style['calculator_action']}>
            <div className={style['calculator_action-text']}>
              <div className={style['radiosq__row']}>
                <input
                  type="checkbox"
                  id="guide1"
                  checked={isAccept}
                  onChange={() => {
                    handleSubmit({ isAcceptNote: !isAccept })
                  }}
                />
                <label htmlFor="guide1" className={style['radiosq__row__item']}>
                  注意事項に同意して利用する
                </label>
              </div>
            </div>
            <Link href="/simulator/simulator_1">
              <a className={[style['calculator_button'], isAccept ? '' : style['disabled']].join(' ')}>開始する</a>
            </Link>
          </div>
        </div>
        <Notes />
      </div>
    </>
  )
}

export default SimulatorTop
