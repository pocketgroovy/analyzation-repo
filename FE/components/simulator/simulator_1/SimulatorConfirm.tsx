import { useDataParent } from 'hooks/useDataParent'
import { useSearchWiki } from 'hooks/useSearchWiki'
import { useEffect, useState } from 'react'
import adminResource from 'services/adminResource'
import { adjustCastName } from 'utils/formats'
import ErrorModal from './ErrorModal'
import style from './style.module.css'

export interface Props {
  onBack: (step: number) => void
  onNext: (step: number) => void
  onUpdateResultSearch: (value: any, key: string) => void
}

const SimulatorConfirm = (props: Props) => {
  const [name, setName] = useSearchWiki()
  const [dataParent, handleSubmit] = useDataParent()
  const [openModal, setOpenModal] = useState(false)

  const handleAccept = async () => {
    fetchWiki()
  }

  const fetchWiki = async () => {
    const googleSearchCastId = dataParent.resultSearch.googleSearchCastId
    const profileCode = dataParent.resultSearch.profileCode
    const wikiUrl = dataParent.resultSearch.wikiLink
    
    let result = await adminResource.wikiAccept(googleSearchCastId, profileCode, wikiUrl)
    
    if (result.status == 200) {
      const _result = { ...result.data }
      handleSubmit({ resultWikiAccept: _result })
      props.onNext(4)
    } else {
      setOpenModal(true)
    }
  }
  return (
    <>
      <div className={style['calculator01']}>
        <div className={style['calculator01_title']}>こちらの方でお間違いありませんか？</div>
        <div className={style['calculator__confirm']}>
          <div className={style['calculator01_castName']} style={{ marginBottom: '40px' }}>
            <div>
              {adjustCastName(name)}
              <span>さん</span>
            </div>
            <p className={style['calculator__confirm-text']}>リンク先から取得した情報が正しいか確認してください</p>
          </div>
          <div className={style['calculator__confirm-info']}>
            <div className={style['calculator__confirm-infoWiki']}>
              <div className={style['wiki']}>
                <span>Wikipedia</span>
              </div>
              {dataParent.resultSearch.wikiLink != 99 && dataParent.resultSearch.wikiLink !== '' ? (
                <div className={style['cast-name']}>
                  <a href={`${dataParent.resultSearch.wikiLink}`} target="_blank" rel="noreferrer">
                    {name}
                    <span>さんのWikipedia</span>
                    <img src="/images/client/target_blank.png" style={{ width: '14px', height: '14px' }} />
                  </a>
                </div>
              ) : (
                <div className={style['cast-nameNull']}>URLを取得できませんでした</div>
              )}
            </div>
            <div className={style['calculator__confirm-infoProf']}>
              <div className={style['wiki']}>
                <div className={style['sub-wiki']}>
                  <div className={style['sub-wiki1']}>クラウドキャスティング</div>公開プロフィール
                </div>
              </div>
              {dataParent.resultSearch.profileCode ? (
                <div className={style['cast-name']}>
                  <a href={`/profile/${dataParent.resultSearch.profileCode}`} target="_blank" rel="noreferrer">
                    {name}
                    <span>さんの登録プロフィール</span>
                    <img src="/images/client/target_blank.png" style={{ width: '14px', height: '14px' }} />
                  </a>
                </div>
              ) : (
                <div className={style['cast-nameNull']}>URLを取得できませんでした</div>
              )}
            </div>
          </div>
        </div>
        <div className={style['calculator__link']}>
          <p>
            wikipedia・公開プロフィールのURLが間違っている場合は
            <br />
            「修正する」から正しいURLを入力してください
          </p>
        </div>
        <div className={style['btn-area']}>
          <div className={style['calculator__back']} onClick={() => props.onBack(1)}>
            <img src="/images/client/arrow_toright_333.png" />
          </div>
          <div>
            <button className={style['calculator__btn-back']} onClick={() => props.onNext(3)}>
              修正する
            </button>
            <button className={style['calculator__btn-next']} onClick={handleAccept}>
              開始する
            </button>
          </div>
          <div style={{ width: '60px' }}></div>
        </div>
      </div>
      {openModal && <ErrorModal onClose={() => setOpenModal(false)} />}
    </>
  )
}

export default SimulatorConfirm
