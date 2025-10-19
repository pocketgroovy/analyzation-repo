import style from './style/analysis.module.css'
import SNSChart from './snsChart'
import { formatShortNumber } from 'utils/formats'
import { getHeaderName, roundNumber } from 'utils/profile'
import { useEffect, useState } from 'react'

const Analysis = ({
  sns,
  snsFollower,
  snsRate,
  avgComment,
  avgLike,
  snsFollowerBefore,
  snsListFollower,
  snsListRate,
  snsListDate,
  userName,
}: {
  sns: any
  snsFollower: number
  snsRate: number
  avgComment: number
  avgLike: number
  snsFollowerBefore: number
  snsListFollower: number[]
  snsListRate: number[]
  snsListDate: number[]
  userName: any
}) => {
  const [compareNumber, setCompareNumber] = useState('—')
  const [compareText, setCompareText] = useState(style['equal-text'])
  const [compareIcon, setCompareIcon] = useState(style['equal-icon'])
  const [rateAvg, setRateAvg] = useState('データ取得中')
  const [commentAvg, setCommentAvg] = useState('データ取得中')
  const [likeAvg, setLikeAvg] = useState('データ取得中')

  const checkNullArray = (arr: number[]) => {
    return arr?.every((item) => item === null)
  }

  const checkNullCrawling = () => {
    return checkNullArray(snsListFollower) && checkNullArray(snsListRate)
  }
  
  const getSNSStyle = (sns: any) => {
    switch (sns) {
      case 'instagram':
        return style['instagram-icon']
      case 'youtube':
        return style['youtube-icon']
      case 'twitter':
        return style['twitter-icon']
      case 'tiktok':
        return style['tiktok-icon']
    }
  }

  const getTextStyle = () => {
    if (!checkNullCrawling() && sns != 'twitter' && sns != 'tiktok') return style['bold-text']
    else return style['normal-text']
  }

  const getNumberFollow = (follow: number) => {
    if (follow) {
      if (follow < 10000) {
        return follow
      } else {
        return formatShortNumber(follow)
      }
    }
    return 0
  }

  const getCompareNumber = (num1: number, num2: number) => {
    if (num1 && num2) {
      if (num1 != num2) {
        const percent = (Math.abs(num1 - num2) / num1) * 100
        return roundNumber(percent, 1).toString()
      }
    }
    return '—'
  }

  const getData = () => {
    if (snsFollower && snsFollowerBefore) {
      const number = getCompareNumber(snsFollowerBefore, snsFollower)
      setCompareNumber(number)
      if (snsFollower > snsFollowerBefore) {
        setCompareIcon(style['greater-icon'])
        setCompareText(style['green-text'])
      } else if (snsFollower < snsFollowerBefore) {
        setCompareIcon(style['less-icon'])
        setCompareText(style['red-text'])
      }
    }
    if (sns == 'twitter' || sns == 'tiktok') {
      setRateAvg('- - -')
      setCommentAvg('- - -')
      setLikeAvg('- - -')
    }
    if (!checkNullCrawling() && sns != 'twitter' && sns != 'tiktok') {
      setRateAvg(roundNumber(snsRate, 2).toLocaleString('en'))
      setCommentAvg(roundNumber(avgComment, 0).toLocaleString('en'))
      setLikeAvg(roundNumber(avgLike, 0).toLocaleString('en'))
    }
    if (sns == 'youtube') {
      setRateAvg(roundNumber(snsRate, 0).toLocaleString('en'))
    }
  }

  useEffect(() => {
    getData()
  }, [])

  return (
    <>
      <div className={style['container']}>
        <div className={style['header']}>
          <div className={`${style['header-icon']} ${getSNSStyle(sns)}`}></div>
          <div className={style['header-name']}>
            <p>{getHeaderName(sns)}</p>
            <p>
              {sns != 'instagram' && sns != 'youtube' ? '@' : ''}
              {userName}
            </p>
          </div>
        </div>
        <div className={style['statistic']}>
          <div className={style['item']}>
            <p className={style['item-header']}>{sns == 'youtube' ? '登録者数' : 'フォロワー数'}</p>
            {!checkNullCrawling() ? (
              <div className={style['follower-number']}>
                <p className={style['bold-text']}>{getNumberFollow(snsFollower)}</p>
                <p className={style['hito']}>{snsFollower < 10000 ? '人' : '万人'}</p>
                <p className={`${style['compare-text']}`}>先月比</p>
                <div className={compareIcon}></div>
                <div className={compareText}>
                  {compareNumber}
                  {' %'}
                </div>
              </div>
            ) : (
              <p className={style['normal-text']}>データ取得中</p>
            )}
          </div>
          <div className={`${style['rate']} ${style['item']}`}>
            <p className={style['item-header']}>{sns == 'youtube' ? '平均再生回数' : 'エンゲージ率'}</p>
            <div className={style['rate-content']}>
              <p className={getTextStyle()}>{rateAvg}</p>
              <p className={style['percent']}>
                {rateAvg != 'データ取得中' && sns != 'twitter' && sns != 'tiktok' && sns != 'youtube' && '%'}
              </p>
            </div>
          </div>
          <div className={`${style['number-comment']} ${style['item']}`}>
            <p className={style['item-header']}>平均コメント数</p>
            <p className={getTextStyle()}>{commentAvg}</p>
          </div>
          <div className={`${style['number-like']} ${style['item']}`}>
            <p className={style['item-header']}>{sns == 'youtube' ? '平均高評価数' : '平均いいね数'}</p>
            <p className={getTextStyle()}>{likeAvg}</p>
          </div>
        </div>
        {!checkNullCrawling() && (
          <div className={style['sns-chart']}>
            <SNSChart sns={sns} snsListDate={snsListDate} snsListFollower={snsListFollower} snsListRate={snsListRate} />
          </div>
        )}
      </div>
    </>
  )
}

export default Analysis
