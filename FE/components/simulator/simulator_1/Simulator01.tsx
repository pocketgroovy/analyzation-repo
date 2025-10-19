import { useDataParent } from 'hooks/useDataParent'
import { useSearchWiki } from 'hooks/useSearchWiki'
import { GetServerSideProps, NextPage } from 'next'
import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'
import adminResource from 'services/adminResource'
import Loading from '../common/Loading/Loading'
import ErrorModalSearch from './ErrorModalSearch'
import ProfileEdit from './ProfileEdit'
import SimulatorConfirm from './SimulatorConfirm'
import SimulatorEdit from './SimulatorEdit'
import SimulatorResult from './SimulatorResult'
import style from './style.module.css'

const Simulator01: NextPage = ({ subdomain, authCookie }: any) => {
  const router = useRouter()
  const [dataParent, handleSubmit] = useDataParent()
  const [openModal, setOpenModal] = useState(false)
  const [selectGroup, setSelectGroup] = useState(0)
  const [step, setStep] = useState(dataParent?.childOfStep1 || 1)
  const [name, setName] = useSearchWiki()
  const [showLoading, setShowLoading] = useState(false)

  const handleChangeName = (e: any) => {
    let value = e.target.value
    if (value[value.length - 1] === ' ' && value[value.length - 2] === ' ') {
      value = value.trim()
    }
    setName(value)
  }

  const validate = (value: string) => {
    const textJP = /[一-龠]+|[ぁ-ゔ]+|[ァ-ヴー]+|[々〆〤ヶ]+/u
    return textJP.test(value) && value.length > 2
  }

  const jumpStep = (step: number) => {
    setStep(step)
    setOpenModal(false)
  }

  const backStep = (step: number) => {
    setStep(step)
  }

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleBack = () => {
    handleSubmit({ childOfStep1: 1 })
    changePage('/simulator')
  }

  const handleConfirm = () => {
    if (validate(name)) {
      handleFetchData()
    } else {
      setOpenModal(true)
    }
  }

  const handleFetchData = () => {
    fetchDataSearch()
    jumpStep(2)
  }

  const handleChangeUpdateResultSearch = (value: any, key: string) => {
    handleSubmit({resultSearch: { ...dataParent.resultSearch, [key]: value }})
  }

  const handleChange = (e: any) => {
    setSelectGroup(e.target.value)
  }

  const fetchDataSearch = async () => {
    setShowLoading(true)
    const isGroup = selectGroup == 1
    const result = await adminResource.getSearchWikiResult(name, isGroup, subdomain, authCookie)
    setShowLoading(false)
    if (result.data) {
      handleSubmit({resultSearch: { ...result.data, updated: false }})
    }
  }

  useEffect(() => {
    window.scrollTo({
      top: 0,
    });
  }, [step])

  return (
    <>
      {step === 1 && (
        <div className={style['calculator01']}>
          <div className={style['calculator01_title']}>オファーしたい方の名前を入力してください。</div>
          <div className={style['calculator__radio']}>
            <input id="Individual" value={0} type="radio" checked={selectGroup == 0} onChange={handleChange} />
            <label htmlFor="Individual" className={style['calculator__radio__label']}>
              個人
            </label>
            <input id="group" value={1} type="radio" checked={selectGroup == 1} onChange={handleChange} />
            <label htmlFor="group" className={style['calculator__radio__label']}>
              グループ
            </label>
          </div>
          <div className={style['calculator__form']}>
            <input
              name="name"
              value={name}
              type="text"
              default-text="--"
              placeholder="プレースホルダ"
              onChange={handleChangeName}
            />
          </div>
          <div className={style['btn-area']}>
            <div
              className={style['calculator__back']}
              onClick={handleBack}
            >
              <img src="/images/client/arrow_toright_333.png" />
            </div>
            <button
              className={[
                style['calculator__btn'],
                name.length == 0 ? style['disabled'] : '',
              ].join(' ')}
              onClick={handleConfirm}
            >
              次へ
            </button>
            <div style={{ width: '60px' }}></div>
          </div>
        </div>
      )}
      {step == 2 && (
        <SimulatorConfirm onBack={backStep} onUpdateResultSearch={handleChangeUpdateResultSearch} onNext={jumpStep} />
      )}
      {step == 3 && (
        <SimulatorEdit onBack={backStep} onNext={jumpStep} />
      )}
      {step == 4 && <SimulatorResult onBack={backStep} onNext={jumpStep} />}
      {step == 5 && <ProfileEdit onBack={backStep} onNext={jumpStep} />}
      {openModal && <ErrorModalSearch onClose={() => setOpenModal(false)} onSubmit={handleFetchData} />}
      {showLoading && <Loading show={showLoading} />}
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ req }) => {
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''
  
  const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
  return {
    props: {
      subdomain: subdomain,
      authCookie: authCookie,
    },
  }
}

export default Simulator01
