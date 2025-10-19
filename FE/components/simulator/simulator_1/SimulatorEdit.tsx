import { useDataParent } from 'hooks/useDataParent'
import { useState } from 'react'
import adminResource from 'services/adminResource'
import style from './style.module.css'
import ErrorModal from './ErrorModal'
import { adjustCastName } from 'utils/formats'
import { useSearchWiki } from 'hooks/useSearchWiki'

export interface Props {
  onBack: (step: number) => void
  onNext: (step: number) => void
}

const SimulatorEdit = (props: Props) => {
  const linkWeb = window.location.origin
  const [dataParent, handleSubmit] = useDataParent()
  const [wikiURL, setWikiURL] = useState(dataParent.resultSearch.wikiLink == 99 ? '' : dataParent.resultSearch.wikiLink)
  const [profileCode, setProfileCode] = useState<any>(
    dataParent.resultSearch.profileCode ? `${linkWeb}/profile/${dataParent.resultSearch.profileCode}` : ''
  )
  const [openModal, setOpenModal] = useState(false)
  const [active, setActive] = useState(false)
  const [active1, setActive1] = useState(false)
  const [name, setName] = useSearchWiki()

  const checkNull = (value: any) => {
    if (!value || value == 'null' || value == 'undefined') {
      return true
    }
    return false
  }

  const fetchUpdateWiki = async () => {
    const _profileCodePosition = profileCode.lastIndexOf('/') + 1
    const _profileCode = profileCode.substring(_profileCodePosition)
    handleSubmit({ resultSearch: { ...dataParent.resultSearch, wikiLink: wikiURL, profileCode: _profileCode } })
    props.onBack(2)
  }

  const handleEdit = () => {
    fetchUpdateWiki()
  }

  const checkDisabled = () => {
    if (!(validateInputWiki(wikiURL) && validateInputProf(profileCode)))
      return true
    return false
  }

  const validateInputWiki = (value: string) => {
    if (!value.trim()) return true
    if (value.length > 0) {
      return value.includes('wikipedia.org/')
    }
    return false
  }
  const validateInputProf = (value: string) => {
    const linkWeb = window.location.origin
    if (!value.trim()) return true
    if (value.length > 0) {
      return value.includes(`${linkWeb}/profile`)
    }
    return false
  }

  return (
    <>
      <div className={style['calculator01']}>
        <div className={style['calculator01_title']} style={{ marginBottom: '60px', paddingBottom: 0 }}>
          URLの修正
        </div>
        <div className={style['calculator01_castName']}>
          <div>
            {adjustCastName(name)}
            <span>さん</span>
          </div>
          <p className={style['calculator__confirm-text']}>リンク先を確認してください</p>
        </div>
        <div className={style['calculator__edit']}>
          <div className={style['calculator__edit-title']}>WikipediaのURLを入力してください</div>
          <div className={style['calculator__form']} style={{ marginBottom: '30px' }}>
            <input
              name="wikiLink"
              value={wikiURL}
              type="text"
              onChange={(e: any) => {
                setWikiURL(e.target.value)
                setActive1(true)
              }}
              placeholder="https://ja.wikipedia.org/wiki/name"
            />
          </div>
          <div>
            <div className={style['calculator__edit-text']}>
              Wikipediaが存在しない場合はこちらのボタンを選択してください
            </div>
            <button
              className={[style['calculator__edit-btn'], !wikiURL ? style['active'] : ''].join(' ')}
              onClick={() => {
                setWikiURL('')
                setActive1(true)
              }}
            >
              Wikipediaなし
            </button>
          </div>
        </div>
        <div className={style['calculator__edit']} style={{ marginTop: '20px', marginBottom: '60px' }}>
          <div className={style['calculator__edit-title']}>
            クラウドキャスティングの公開プロフィールのURLを入力してください
          </div>
          <div className={style['calculator__form']} style={{ marginBottom: '30px' }}>
            {dataParent.resultSearch.profileCode ? (
              <input
                name="profLink"
                value={profileCode}
                type="text"
                placeholder="https://cloudcasting.jp/profile/xxxxxxxx"
                onChange={(e: any) => {
                  setProfileCode(e.target.value)
                  setActive(true)
                }}
              />
            ) : (
              <input
                name="profLink"
                value={profileCode}
                type="text"
                onChange={(e: any) => {
                  setProfileCode(e.target.value)
                  setActive(true)
                }}
                placeholder="https://cloudcasting.jp/profile/xxxxxxxx"
              />
            )}
          </div>
          <div>
            <div className={style['calculator__edit-text']}>
              公開プロフィールが存在しない場合はこちらをボタンを選択してください
            </div>
            <button
              className={[style['calculator__edit-btn'], !profileCode ? style['active'] : ''].join(' ')}
              onClick={() => {
                setProfileCode('')
                setActive(true)
              }}
            >
              登録プロフィールなし
            </button>
          </div>
          <div className={style['calculator__link']}>
            <p>公開プロフィールは以下のリンク先から検索することができます</p>
            <a href="/client/home/search" target="_blank">
              クラウドキャスティングでプロフィールを検索する ≫
            </a>
          </div>
        </div>

        <div className={style['btn-area']}>
          <div className={style['calculator__back']} onClick={() => props.onBack(2)}>
            <img src="/images/client/arrow_toright_333.png" />
          </div>
          <div>
            <button
              className={[style['calculator__btn-next'], checkDisabled() ? style['disabled'] : ''].join(' ')}
              onClick={handleEdit}
            >
              次へ
            </button>
          </div>
          <div style={{ width: '60px' }}></div>
        </div>
      </div>
      {openModal && <ErrorModal onClose={() => setOpenModal(false)} />}
    </>
  )
}

export default SimulatorEdit
