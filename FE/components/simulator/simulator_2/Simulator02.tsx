import { useDataParent } from 'hooks/useDataParent'
import { useSearchWiki } from 'hooks/useSearchWiki'
import { useEffect, useState } from 'react'
import OfferAgreement from './OfferAgreement'
import OfferEvent from './OfferEvent'
import OfferSNS from './OfferSNS'
import style from './style.module.css'
import { useRouter } from 'next/router'
import Image from 'next/image'
import { adjustCastName } from 'utils/formats'

const Simulator02 = () => {
  const router = useRouter()
  const [dataParent, handleSubmit] = useDataParent()
  const [name, setName] = useSearchWiki()
  const [step, setStep] = useState(dataParent?.childOfStep2 || 0)
  const backStep = () => {
    setStep(0)
    handleSubmit({ childOfStep2: 0 })
  }

  const checkEnableSNSOffer = () => {
    if (
      dataParent.castRank?.existsInstagram ||
      dataParent.castRank?.existsTwitter ||
      dataParent.castRank?.existsYoutube ||
      dataParent.castRank?.existsTiktok
    ) {
      return true
    } else {
      return false
    }
  }

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleBackProfEdit = () => {
    handleSubmit({ childOfStep1: 5 })
    changePage('/simulator/simulator_1')
  }

  useEffect(() => {
    window.scrollTo({
      top: 0,
    })
  }, [step])

  return (
    <>
      {step == 0 && (
        <div className={style['calculator02']}>
          <div className={style['calculator02_title']}>オファーする「仕事の内容」を選択してください</div>
          <div className={style['calculator02_castName']} style={{ marginBottom: '40px' }}>
            <div>
              {adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span>
            </div>
            <p className={style['calculator__confirm-text']}>オファーする「仕事の内容」を下記より選択してください</p>
          </div>
          <div className={style['calculator__offer']}>
            <div className={style['calculator__offer-item']}>
              <div className={style['calculator__offer-itemName']}>イベントへの出演</div>
              <Image width="245px" height="150px" src="/images/client/group-3.png" alt="icon" />
              <div className={style['calculator__offer-itemText']}>
                地域の催事やPRのためのイベントに出
                <br />
                演を依頼する
              </div>
              <button className={style['calculator__offer-itemBtn']} onClick={() => setStep(1)}>
                依頼内容を入力する
              </button>
            </div>
            <div className={style['calculator__offer-item']}>
              <div className={style['calculator__offer-itemName']}>肖像利用契約</div>
              <Image width="245px" height="150px" src="/images/client/group-31.png" alt="icon" />
              <div className={style['calculator__offer-itemText']}>
                広告制作などを目的とした肖像利用契
                <br />
                約を依頼する
              </div>
              <button className={style['calculator__offer-itemBtn']} onClick={() => setStep(2)}>
                依頼内容を入力する
              </button>
            </div>
            <div className={style['calculator__offer-item']}>
              <div className={style['calculator__offer-itemName']}>SNSでのPR</div>
              <Image width="245px" height="150px" src="/images/client/group-32.png" alt="icon" />
              <div className={style['calculator__offer-itemText']}>
                SNSやYouTubeでのPRやタイアップを
                <br />
                依頼する
              </div>
              <button
                className={[style['calculator__offer-itemBtn'], checkEnableSNSOffer() ? '' : style['disabled']].join(
                  ' '
                )}
                onClick={() => {
                  setStep(3)
                  handleSubmit({ selectedOfferSNS: {} })
                }}
              >
                依頼内容を入力する
              </button>
              <div className={style['calculator__offer-itemNote']}>
                ※ プロフィール情報取得時にSNS情報が取得できている場合のみ選択できます。
              </div>
              <div style={{ textAlign: 'right' }}>
                <a style={{ cursor: 'pointer' }} onClick={handleBackProfEdit}>
                  SNS情報を入力する ≫
                </a>
              </div>
            </div>
          </div>
        </div>
      )}
      {step == 1 && <OfferEvent onBack={backStep} />}
      {step == 2 && <OfferAgreement onBack={backStep} />}
      {step == 3 && <OfferSNS onBack={backStep} />}
    </>
  )
}

export default Simulator02
