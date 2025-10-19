import { useSearch } from 'hooks/useSearchCast'
import { useEffect, useState } from 'react'
import style from '../CastManager/styleCastManager.module.css'

export type recommendCast = {
  bmsImageHash1: any
  productImage: any
  productName: any
  seenFlag: any
  status: any
  userId: any
  userName: any
}

const LeftSearch = ({ data, changeSelectedRecommend, castId, recommendList }: any) => {
  const [listCast, setListCast] = useState<recommendCast[]>(recommendList)
  const [keyword, setKeyWord] = useState('')
  const [selectStatus, setSelectStatus] = useState(4)

  const handleSearch = () => {
    if (selectStatus != 4) {
      setListCast(recommendList)
      const recommendCasts = recommendList.filter((cast: recommendCast) => cast.status == selectStatus)
      const resultCast = recommendCasts?.filter((cast: any) => {
        return cast.userName.includes(keyword)
      })
      setListCast(resultCast)
    } else {
      const resultCast = recommendList?.filter((cast: any) => {
        return cast.userName.includes(keyword)
      })
      setListCast(resultCast)
    }
  }
  
  const handleChangeValueSearch = (e: any) => {
    if (e.target.name === 'castRecommendName') {
      setKeyWord(e.target.value)
    } else {
      setSelectStatus(e.target.value)
    }
  }

  useEffect(() => {
    handleSearch()
  }, [selectStatus])

  useEffect(() => {
    setListCast(recommendList)
  }, [recommendList])

  useEffect(() => {
    console.log('data = ', recommendList)
    const castRecommendId = localStorage.getItem('recommendCastId')
    if (castRecommendId) {
      changeSelectedRecommend(castRecommendId)
      localStorage.removeItem('recommendCastId')
    }
  },[])

  return (
    <>
      <div className={style['offerCast-left']}>
        <div className={style['offerCast-left__search']}>
          <div className={style['offerCast-left__castname']}>
            <p>キャスト名</p>
            <div className={style['offerCast-left__searchbox']}>
              <input type="text" name="castRecommendName" placeholder="部分一致" onChange={handleChangeValueSearch} />
              <button onClick={handleSearch}></button>
            </div>
          </div>
          <div className={style['offerCast-left__regidate']}>
            <p>ステータス</p>
            <select name="regidate" onChange={handleChangeValueSearch}>
              <option value="4">すべて</option>
              <option value="2">見送り</option>
              <option value="1">指名済</option>
              <option value="0">未判定</option>
            </select>
          </div>
        </div>
        {listCast && listCast.length > 0 && (
          <ul className={style['offerCast-left__castlist']}>
            {listCast.map((cast: any, index: number) => {
              return (
                <div
                  key={index}
                  className={`${style['offerCast-left__index']} ${castId == cast.userId ? style['selected'] : ''}`}
                  onClick={() => {
                    changeSelectedRecommend(cast.userId)
                  }}
                >
                  <div
                    style={{ backgroundImage: `url(${cast.bmsImageHash1})` }}
                    className={`${style['offerCast-left__thumb']} ${style['usrimg_c']}`}
                  ></div>
                  <div className={style['offerCast-left__castNameBox']}>
                    <div className={style['offerCast-left__castName']}>
                      <div style={{lineHeight: '20px', width: '80%'}}>
                        <a className={style['offerCast-left__castName--name']}>{cast.userName}</a>
                        <p style={{fontSize: '12px', color: '#aba8ab'}}>{cast.profileCode}</p>
                      </div>
                      {cast.seenFlag === 0 && (
                        <div>
                          <span className={style['offerCast-left__newBadge']}>●</span>
                        </div>
                      )}
                      {cast.status === 1 && (
                        <div className={style['offerCast-left__status']} style={{ marginLeft: 'auto' }}>
                          指名済
                        </div>
                      )}
                      {cast.status === 0 && (
                        <div className={style['offerCast-left__status']} style={{ marginLeft: 'auto' }}>
                          未判定
                        </div>
                      )}
                      {cast.status === 2 && (
                        <div className={style['offerCast-left__status']} style={{ marginLeft: 'auto' }}>
                          見送り
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              )
            })}
          </ul>
        )}
      </div>
    </>
  )
}

export default LeftSearch
