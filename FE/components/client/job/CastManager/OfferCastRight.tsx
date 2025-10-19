import { useEffect, useState } from 'react'
import JobMultipleJudgementModal from '../Modal/JobMultipleJudgementModal'
import JobMultipleMessageListModal from '../Modal/JobMultipleMessageListModal'
import CastDraftList from './CastDraftList'
import EntryDetail from './EntryDetail'
import JobMessage from './JobMessage'
import Profile from './Profile'
import style from './styleCastManager.module.css'
import TabSelect from './TabSelect'

const OfferCastRight = ({ data, subscriber }: any) => {
  const [tab, setTab] = useState(1)
  const [targetsubscriber, setTargetsubscriber] = useState<any[]>([])
  const [targetCast, setTargetCast] = useState<any[]>([])
  const [openSendMessageModal, setOpenSendMessageModal] = useState(false)
  const [openMultipleJudgementModal, setOpenMultipleJudgementModal] = useState(false)
  let domainNameGet = ''
  try {
    domainNameGet = document.domain
  } catch {
    domainNameGet = ''
  }
  const dowloadCSV = () => {
    window.location.href =
      window.location.origin + '/client/api/subscriberCsv/' + data.job.id + '?domainName=' + domainNameGet
  }
  const checkOpenSendMessageModal = () => {
    if (
      data.job.jobStatusCode != 1 &&
      data.job.jobStatusCode != 2 &&
      data.job.jobStatusCode != 3 &&
      data.job.jobStatusCode != 4 &&
      data.job.jobStatusCode != 13 &&
      data.job.jobStatusCode != 14
    ) {
      return true
    }
    return false
  }
  const initTargetCast = () => {
    let arrTargetCast = []
    for (var i = 0; i < data.castList.length; i++) {
      if (data.castList[i].subscriberStatus == 0 || data.castList[i].subscriberStatus == 3) {
        arrTargetCast.push(data.castList[i])
        setTargetCast(arrTargetCast)
      }
    }
  }
  const initTargetsubscriber = () => {
    const arrTargetsubscriber = []
    for (var i = 0; i < data.castList.length; i++) {
      if (data.job.jobType == 0) {
        if (data.castList[i].subscriberStatus == 2 || data.castList[i].subscriberStatus == 3) {
          arrTargetsubscriber.push(data.castList[i])
          setTargetsubscriber(arrTargetsubscriber)
        }
      } else {
        if (
          data.castList[i].subscriberStatus == 7 ||
          data.castList[i].subscriberStatus == 8 ||
          data.castList[i].subscriberStatus == 9 ||
          data.castList[i].subscriberStatus == 10
        ) {
          arrTargetsubscriber.push(data.castList[i])
          setTargetsubscriber(arrTargetsubscriber)
        }
      }
    }
  }
  const handleOpenMessageModal = () => {
    if (checkOpenSendMessageModal()) {
      initTargetsubscriber()
      setOpenSendMessageModal(!openSendMessageModal)
    }
  }
  const handleOpenMultipleJudgementModal = () => {
    if (data.job.jobType == 0 && data.castList?.length > 1) {
      initTargetCast()
      setOpenMultipleJudgementModal(!openMultipleJudgementModal)
    }
  }

  useEffect(() => {
    let storedValue = sessionStorage.getItem("onReload");
    storedValue = storedValue == null ? false : JSON.parse(storedValue)
    if(!storedValue){
      setTab(1)
    }
  }, [subscriber])
  
  useEffect(() => {
    let storedValue = sessionStorage.getItem("onReload");
    console.log('storedValue', storedValue);
    storedValue = storedValue == null ? false : JSON.parse(storedValue)
    console.log('tabJobManager', sessionStorage.getItem('tabJobManager') );
    if(!storedValue){
      setTab(1)
    } else {
      setTab(JSON.parse(sessionStorage.getItem('tabJobManager') || '1'))
    }
  }, [])

  return (
    <>
      <div className={style['offerCast-right']}>
        <div className={`${style['offerCast-optionMenu']} ${style['pc']}`}>
          <div className={style['offerCast-optionMenu__right']} style={{ display: 'flex' }}>
            {data.job.jobType == 0 && data.castList.length > 1 && (
              <div onClick={handleOpenMultipleJudgementModal}>
                <a className={`${style['offerCast-optionMenu__left--item']} ${style['users']}`}>キャストを一括判定</a>
              </div>
            )}

            <div onClick={handleOpenMessageModal}>
              <a className={`${style['offerCast-optionMenu__left--item']} ${style['message']}`}>メッセージの一括送信</a>
            </div>
            <div onClick={dowloadCSV}>
              <a className={`${style['offerCast-optionMenu__right--item']} ${style['upload-cloud']}`}>
                CSVダウンロード
              </a>
            </div>
          </div>
        </div>
        <TabSelect
          data={data}
          subscriber={subscriber}
          onChange={(value: number) => {
            setTab(value)
            sessionStorage.setItem('tabJobManager', JSON.stringify(value))
          }}
          active={tab}
        />
        {tab === 1 && <Profile data={subscriber} />}
        {tab === 2 && <EntryDetail subscriber={subscriber} data={data} />}
        {tab === 3 && <JobMessage job={data.job} data={subscriber} dataJob={data} />}
        {tab === 4 && <CastDraftList subscriber={subscriber} data={data} />}
      </div>
      {openSendMessageModal && (
        <JobMultipleMessageListModal
          job={data.job}
          onClose={() => setOpenSendMessageModal(false)}
          data={targetsubscriber}
        />
      )}
      {openMultipleJudgementModal && (
        <JobMultipleJudgementModal
          open={openMultipleJudgementModal}
          onClose={() => setOpenMultipleJudgementModal(false)}
          data={targetCast}
          job={data.job}
        />
      )}
    </>
  )
}

export default OfferCastRight
