import { useDataParent } from 'hooks/useDataParent'
import { useSearchWiki } from 'hooks/useSearchWiki'
import { useEffect, useState } from 'react'
import adminResource from 'services/adminResource'
import { adjustCastName, formatShortDate } from 'utils/formats'
import style from './style.module.css'

export interface Props {
  onBack: (step: number) => void
  onNext: (step: number) => void
}
const ProfileEdit = (props: Props) => {
  var numberOfYears = new Date().getFullYear()
  const _years = Array.from(new Array(numberOfYears - 1899), (val: any, i: any) => numberOfYears - i)

  const months = Array.from(new Array(12), function (val, i) {
    return i + 1
  })
  const days = Array.from(new Array(31), function (val, i) {
    return i + 1
  })
  const [name, setName] = useSearchWiki()
  const [dataParent, handleSubmit] = useDataParent()
  const [year, setYear] = useState<any>('')
  const [month, setMonth] = useState<any>('')
  const [date, setDate] = useState<any>('')
  const [genreId, setGenreId] = useState(dataParent?.resultWikiAccept?.genreId)
  const [genreList, setGenreList] = useState<any>()
  const [twitterLabel, setTwitterLabel] = useState(dataParent?.resultWikiAccept?.twitterLabel)
  const [twitterFollow, setTwitterFollow] = useState(dataParent?.resultWikiAccept?.twitterFollower || '')
  const [instaLabel, setInstaLabel] = useState(dataParent?.resultWikiAccept?.instagramLabel)
  const [instaFollow, setInstaFollow] = useState(dataParent?.resultWikiAccept?.instagramFollower || '')
  const [youtubeLabel, setYoutubeLabel] = useState(dataParent?.resultWikiAccept?.youtubeLabel)
  const [youtubeFollow, setYoutubeFollow] = useState(dataParent?.resultWikiAccept?.youtubeFollower || '')
  const [tiktokLabel, setTiktokLabel] = useState(dataParent?.resultWikiAccept?.tiktokLabel)
  const [tiktokFollow, setTiktokFollow] = useState(dataParent?.resultWikiAccept?.tiktokFollower || '')

  const convertDate = () => {
    const birthdate = formatShortDate(dataParent?.resultWikiAccept?.birthDate) || ''
    if (birthdate != '') {
      let _birthdate = birthdate.split('/')
      setYear(_birthdate[0])
      let _month = _birthdate[1]
      if (_month[0] == '0') {
        _month = _month[1]
      }
      setMonth(_month)
      let _day = _birthdate[2]
      if (_day[0] == '0') {
        _day = _day[1]
      }
      setDate(_day)
    }
  }

  const handleEditProfile = () => {
    fetchAPIUpdate()
    props.onBack(4)
  }

  const checkDisable = () => {
    if ((year == '' && month == '' && date == '') || (year != '' && month != '' && date != '')) return false
    return true
  }

  const validateFollow = (value: any) => {
    const re = /^[0-9]+$/
    if (value === '' || re.test(value)) {
      return true
    }
    return false
  }

  const fetchListGenre = async () => {
    const result = await adminResource.getListGenre()
    if (result.data) {
      setGenreList(result.data)
    }
  }

  const getBirthDate = () => {
    let reqMonth
    if (month < 10 && month != '') {
      reqMonth = `0${month}`
    } else {
      reqMonth = month
    }
    let reqDate
    if (date < 10 && date != '') {
      reqDate = `0${date}`
    } else {
      reqDate = date
    }
    return `${reqMonth}/${reqDate}`
  }

  const fetchAPIUpdate = async () => {
    const request = {
      id: dataParent.resultWikiAccept.wkId,
      birthDate: year == '' && month == '' && date == '' ? null : `${year}/${getBirthDate()}`,
      genreId: genreId,
      twitterLabel: twitterLabel,
      instaLabel: instaLabel,
      youtubeLabel: youtubeLabel,
      tiktokLabel: tiktokLabel,
      instagramFollowerCount: instaFollow,
      twitterFollower: twitterFollow,
      youtubeFollower: youtubeFollow,
      tiktokFollower: tiktokFollow
    }
    const result = await adminResource.castUpdate(request)
    if (result.data) {
      const _result = { ...result.data }
      handleSubmit({ resultWikiAccept: _result })
    }
  }
  useEffect(() => {
    convertDate()
    fetchListGenre()
  }, [])
  return (
    <>
      <div className={style['calculator01']}>
        <div className={style['calculator01_title']} style={{ marginBottom: '22px' }}>
          プロフィール情報を正しく入力してください
        </div>
        <div className={style['calculator01_castName']}>
          <div>
            {adjustCastName(name)}（{dataParent?.resultWikiAccept?.genreName}）<span>さん</span>
          </div>
        </div>
        <div className={style['calculator__confirm-info']}>
          <div className={style['calculator__confirm-infoWiki']} style={{ borderTop: '1px dashed #cccacb' }}>
            <div className={[style['wiki'], style['result']].join(' ')}>ジャンル</div>
            <div className={style['genre_select']} style={{ paddingLeft: 0, paddingRight: 0 }}>
              <select onChange={(e: any) => setGenreId(e.target.value)} value={genreId}>
                {genreList?.genreScoreList.map((item: any, index: number) => {
                  return (
                    <option key={index} value={item.id} selected={item.id == genreId}>
                      {item.label}
                    </option>
                  )
                })}
              </select>
            </div>
          </div>
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['result']].join(' ')}>生年月日</div>
            <div className={style['birthday_select']}>
              <div className={style['birthday-select']}>
                <select
                  className={style['birthday_select-year']}
                  onChange={(e: any) => setYear(e.target.value)}
                  value={year}
                >
                  <option value=""></option>
                  {_years.map((item: number, index: number) => {
                    return (
                      <option key={`year${index}`} value={item} selected={item == year}>
                        {item}
                      </option>
                    )
                  })}
                </select>
              </div>
              <div className={style['birthday_select-text']}>年</div>
              <div className={style['birthday-select']}>
                <select
                  className={style['birthday_select-month']}
                  onChange={(e: any) => setMonth(e.target.value)}
                  value={month}
                >
                  <option value=""></option>
                  {months.map((item: number, index: number) => {
                    return (
                      <option key={`month${index}`} value={item} selected={item == month}>
                        {item}
                      </option>
                    )
                  })}
                </select>
              </div>
              <div className={style['birthday_select-text']}>月</div>
              <div className={style['birthday-select']}>
                <select
                  className={style['birthday_select-day']}
                  onChange={(e: any) => setDate(e.target.value)}
                  value={date}
                >
                  <option value=""></option>
                  {days.map((day: number, index: number) => {
                    return (
                      <option key={`day${index}`} value={day} selected={day == date}>
                        {day}
                      </option>
                    )
                  })}
                </select>
              </div>
              <div className={style['birthday_select-text']}>日</div>
            </div>
          </div>
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['height']].join(' ')}>Twitter</div>
            <div className={style['form-edit']}>
              <div className={style['account_box']}>
                <div className={style['account']}>
                  アカウント名<span>（半角英数字）</span>
                </div>
                {dataParent?.resultWikiAccept?.twitterLink && (
                  <a href={dataParent?.resultWikiAccept?.twitterLink} rel="noreferrer" target="_blank">
                    確認する
                    <img src="/images/client/target_blank.png" style={{ width: '12px', height: '12px' }} />
                  </a>
                )}
              </div>
              <input
                name="TwitterAccount"
                onChange={(e) => setTwitterLabel(e.target.value)}
                value={twitterLabel}
                type="text"
                placeholder="cloudcasting"
              />
              <div className={style['follower']}>
                フォロワー数<span>（半角数字・カンマ不要）</span>
              </div>
              <input
                name="TwitterFollow"
                onChange={(e) => {
                  if (validateFollow(e.target.value)) {
                    setTwitterFollow(e.target.value)
                  }
                }}
                value={twitterFollow}
                type="text"
                placeholder="6605611"
              />
            </div>
          </div>
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['height']].join(' ')}>Instagram</div>
            <div className={style['form-edit']}>
              <div className={style['account_box']}>
                <div className={style['account']}>
                  アカウント名<span>（半角英数字）</span>
                </div>
                {dataParent?.resultWikiAccept?.instagramLink && (
                  <a href={dataParent?.resultWikiAccept?.instagramLink} rel="noreferrer" target="_blank">
                    確認する
                    <img src="/images/client/target_blank.png" style={{ width: '12px', height: '12px' }} />
                  </a>
                )}
              </div>
              <input
                name="InstagramAccount"
                onChange={(e) => setInstaLabel(e.target.value)}
                value={instaLabel}
                type="text"
                placeholder="cloudcasting"
              />
              <div className={style['follower']}>
                フォロワー数<span>（半角数字・カンマ不要）</span>
              </div>
              <input
                name="InstagramFollow"
                onChange={(e) => {
                  if (validateFollow(e.target.value)) {
                    setInstaFollow(e.target.value)
                  }
                }}
                value={instaFollow}
                type="text"
                placeholder="63960000"
              />
            </div>
          </div>
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['height']].join(' ')}>YouTube</div>
            <div className={style['form-edit']}>
              <div className={style['account_box']}>
                <div className={style['account']}>
                  <a href="https://guide.cloudcasting.jp/howtouse/simulator/handle/" rel="noreferrer" target="_blank">
                    <img style={{ marginBottom: '-2px' }} src="/images/client/question_blue.png" />
                  </a>
                  ハンドル名<span>（半角英数字）</span>
                </div>
                {dataParent?.resultWikiAccept?.youtubeLink && (
                  <a href={dataParent?.resultWikiAccept?.youtubeLink} rel="noreferrer" target="_blank">
                    確認する
                    <img src="/images/client/target_blank.png" style={{ width: '12px', height: '12px' }} />
                  </a>
                )}
              </div>
              <input
                name="YouTubeAccount"
                defaultValue={'@'}
                onChange={(e) => setYoutubeLabel(e.target.value)}
                value={youtubeLabel}
                type="text"
                placeholder="@cloudcasting"
              />
              <div className={style['follower']}>
                登録者数<span>（半角数字・カンマ不要）</span>
              </div>
              <input
                name="YouTubeFollow"
                onChange={(e) => {
                  if (validateFollow(e.target.value)) {
                    setYoutubeFollow(e.target.value)
                  }
                }}
                value={youtubeFollow}
                type="text"
                placeholder="11000000"
              />
            </div>
          </div>
          {/* <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['height']].join(' ')}>TikTok：</div>
            <div className={style['form-edit']}>
              <div className={style['account']}>
                アカウント名<span>（半角数字）</span>
              </div>
              <input style={{border: 'none', backgroundColor: '#cccacb', pointerEvents: 'none'}} name="TiktokAccount" type="text" readOnly />
              <div className={style['follower']}>
                フォロワー数<span>（半角数字・カンマ不要）</span>
              </div>
              <input style={{border: 'none', backgroundColor: '#cccacb', pointerEvents: 'none'}} name="TiktokFollow" type="number" readOnly />
            </div>
          </div> */}

          {/* tiktok */}
          <div className={style['calculator__confirm-infoWiki']}>
            <div className={[style['wiki'], style['height']].join(' ')}>TikTok</div>
            <div className={style['form-edit']}>
              <div className={style['account_box']}>
                <div className={style['account']}>
                  アカウント名<span>（半角英数字）</span>
                </div>
                {dataParent?.resultWikiAccept?.tiktokLink && (
                  <a href={dataParent?.resultWikiAccept?.tiktokLink} rel="noreferrer" target="_blank">
                    確認する
                    <img src="/images/client/target_blank.png" style={{ width: '12px', height: '12px' }} />
                  </a>
                )}
              </div>
              <input
                name="TiktokAccount"
                defaultValue={'@'}
                onChange={(e) => setTiktokLabel(e.target.value)}
                value={tiktokLabel}
                type="text"
                placeholder="@cloudcasting"
              />
              <div className={style['follower']}>
                フォロワー数<span>（半角数字・カンマ不要）</span>
              </div>
              <input
                name="TiktokFollow"
                onChange={(e) => {
                  if (validateFollow(e.target.value)) {
                    setTiktokFollow(e.target.value)
                  }
                }}
                value={tiktokFollow}
                type="text"
                placeholder="63960000"
              />
            </div>
          </div>
          {/* tiktok */}
        </div>

        <div className={style['btn-area']} style={{ marginTop: '60px' }}>
          <div className={style['calculator__back']} onClick={() => props.onBack(4)}>
            <img src="/images/client/arrow_toright_333.png" />
          </div>
          <div>
            <button className={style['calculator__btn-back']} onClick={() => props.onBack(4)}>
              キャンセル
            </button>
            <button
              className={[style['calculator__btn-next'], checkDisable() ? style['disabled'] : ''].join(' ')}
              onClick={handleEditProfile}
            >
              保存
            </button>
          </div>
          <div style={{ width: '60px' }}></div>
        </div>
      </div>
    </>
  )
}

export default ProfileEdit
