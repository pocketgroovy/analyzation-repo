import LeftSearch from './CastRecommendLeftSearch'
import style from '../CastManager/styleCastManager.module.css'
import CastRecommendRight from './CastRecommendRight'
import { useState } from 'react'

const CastRecommend = ({ data }: any) => {
  const [recommendList, setCastRecommendList] = useState(data?.castRecommendList)
  const [castId, setCastId] = useState(data.castRecommendList[0]?.userId)

  return (
    <>
      <div className={style['offerCast-block']}>
        <div className={style['offerCast-block_frame']}>
          <LeftSearch
            recommendList={recommendList}
            data={data}
            castId={castId}
            changeSelectedRecommend={(castId: any) => {
              setCastId(castId)
            }}
          />
          {data.castRecommendList.length !== 0 && (
            <CastRecommendRight castId={castId} jobId={data.job.id} />
          )}
        </div>
      </div>
    </>
  )
}

export default CastRecommend
