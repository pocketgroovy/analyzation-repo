/* eslint-disable @next/next/no-img-element */
import { useSearch } from 'hooks/useSearch'
import { useEffect, useMemo, useState } from 'react'
import CandidateDisplayedListFeatureModal from '../Modal/CandidateDisplayedListFeatureModal'
import JobSubscriberListModal from '../Modal/JobSubscriberListModal'
import CastListManager from './CastListManager'
import style from './styleCastManager.module.css'

let isFirst = true
const OfferCastLeftSearch = ({ data, changeSelectedSubscriber, subscriber, changeDisable }: any) => {
  const [openFeatureeModal, setOpenFeatureeModal] = useState(false)
  const [openSubscriberModal, setOpenSubscriberModal] = useState(false)
  const [castList, setCastList, listFilters] = useSearch(
    data.castList,
    data.job.jobType === 0 ? [0, 1, 2, 3, 4] : [6, 3, 7, 8, 10, 2],
      data.job.jobType
  )
  const [filterPick, setFilterPick] = useState('')
  const [keyword, setKeyWord] = useState('')
  const [selectStatus, setSelectStatus] = useState('')

  const castListFilter = useMemo(() => {
    return castList.filter((cast: any) => {
      if (filterPick == '') return true
      if (filterPick == '1') return cast.candidateFlag == 1
      return cast.externalCheckFlg == 1
    })
  }, [castList, filterPick])
  const handleSearch = () => {
    const _castRecommends = listFilters[selectStatus]
    const resultCast = _castRecommends.filter((cast: any) => {
      return cast.nickname.includes(keyword) || cast.profileCode.includes(keyword)
    })
    setCastList(resultCast)
    // if(resultCast.length != 0) {changeSelectedSubscriber(resultCast[0])}
  }
  const handleChangeValueSearch = (e: any) => {
    if (e.target.name === 'castname') {
      setKeyWord(e.target.value)
    } else {
      setSelectStatus(e.target.value)
    }
  }
  const handleChangePickCast = (e: any) => {
    setFilterPick(e.target.value)
  }
  useEffect(() => {
    if(castListFilter.length != 0) {changeSelectedSubscriber(castListFilter[0])}
  }, [castListFilter])
  useEffect(() => {
    if (!isFirst) {
      handleSearch()
    } else {
      isFirst = false
    }
  }, [selectStatus])
  return (
    <>
      <div className={style['offerCast-left']}>
        <div className={style['offerCast-left__search']}>
          <div className={style['offerCast-left__castname']}>
            <p>キャスト名</p>
            <div className={style['offerCast-left__searchbox']}>
              <input type="text" name="castname" placeholder="部分一致" onChange={handleChangeValueSearch} onKeyDown={handleSearch} />
              <button onClick={handleSearch}></button>
            </div>
          </div>
          {data.job.jobType === 0 && (
            <div className={style['offerCast-left__regidate']}>
              <p>ステータス</p>
              <select onChange={handleChangeValueSearch} name="regidate">
                <option value="">すべて</option>
                <option value="0">未判定</option>
                <option value="1">決済待ち</option>
                <option value="2">起用確定</option>
                <option value="3">検討中</option>
                <option value="4">不採用</option>
              </select>
            </div>
          )}
          {data.job.jobType === 1 && (
            <div className={style['offerCast-left__regidate']}>
              <p>ステータス</p>
              <select onChange={handleChangeValueSearch} name="regidate">
                <option value="">すべて</option>
                <option value="6">回答待ち</option>
                <option value="3">辞退</option>
                <option value="7">キャスト検討中</option>
                <option value="8">キャスト承諾</option>
                <option value="10">成立（合格）</option>
                <option value="2">不成立</option>
              </select>
            </div>
          )}
        </div>
        <div className={style['offerCast-left__search']} style={{ border: '1px solid #d3d8dc', display: 'block' }}>
          <div style={{ verticalAlign: 'middle' }}>
            <div className={`${style['header-list-function-text']} ${style['background-list-function']}`}>
              候補者リスト
            </div>
          </div>
          <div className={style['select-box-list-function']}>
            <select name="candidateStatus" onChange={handleChangePickCast}>
              <option value="">すべてのキャスト</option>
              <option value="1">ピックアップした候補者</option>
              <option value="2">スター付きの候補者</option>
            </select>
          </div>
          <div style={{ display: 'flex' }}>
            <div
              className={`${style['button-link-list-function']} ${
                data.job.jobType == 0 ? style['button-link-list-function-2'] : ''
              }`}
              onClick={() => {
                setOpenFeatureeModal(!openFeatureeModal)
              }}
            >
              <div className={style['label-container-for-button']}>
                <img
                  src="/images/icon-pin-black.png"
                  alt=""
                  style={{ width: '20px', height: '20px', marginRight: '9px' }}
                />
                <a>ピックアップ候補者</a>
              </div>
            </div>
            <div
              className={`${style['button-link-list-function']} ${
                data.job.jobType == 0 ? style['button-link-list-function-2'] : ''
              }`}
              onClick={() => {
                setOpenSubscriberModal(!openSubscriberModal)
              }}
            >
              <div className={style['label-container-for-button']}>
                <img
                  src="/images/icon-share-black.png"
                  alt=""
                  style={{ width: '20px', height: '20px', marginRight: '12px' }}
                />
                <a>候補者リストの共有</a>
              </div>
            </div>
          </div>
        </div>
        <CastListManager
          changeDisable={changeDisable}
          data={data}
          cast={castListFilter}
          changeSelectedSubscriber={changeSelectedSubscriber}
          subscriber={subscriber}
        />
      </div>
      <CandidateDisplayedListFeatureModal
        open={openFeatureeModal}
        onClose={() => setOpenFeatureeModal(false)}
        data={data}
      />
      <JobSubscriberListModal open={openSubscriberModal} onClose={() => setOpenSubscriberModal(false)} data={data} />
    </>
  )
}

export default OfferCastLeftSearch
