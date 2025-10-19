import React, { Fragment, useState, useEffect } from 'react'
import { countryValue, prefectureValue, searchCastGenreValue } from '../../../../utils/jobConstant'
import {
  changeUrlImageToIcon,
  calcAge,
  getExtendWebsiteUrls,
  getExtendWebsiteFollowerCounts,
  getCountExtendWebsites,
} from 'utils/formats'

import { castGenreValue, genderJa, getBirthplace } from 'utils/myPage'
import homeResource from 'services/homeResource'
import AlertMessage from './alertMessage'
import LoadingModal from '~/common/Loading/LoadingModal'
import Image from 'next/image'
import Paginate from '../../../../components/common/Paginate/Paginate'
import style from './style/searchBoxRightMobile.module.css'
import paginateStyle from '../../../../components/common/Paginate/Paginate.module.css'

const SearchBoxRightMobile = React.memo(
  ({
    activedTab,
    totalElements,
    useSearchValue,
    alliance,
    genreTags,
    genreTagsBySubDomain,
    handleChangeSearchLeft,
    handleClickSearchLeft,
    handleChangeSearchBox,
    handleChangeSearchArea,
    handleChangeTab,
    currentPage,
    dataUser,
    castData,
    handleChangePage,
    onSearchParamChange,
    onClickSearchBoxRight,
    onSearchLink,
    showLoading,
    setShowLoading,
    checkedIds,
    queryKeyword,
    paramSearchBox,
    livingCountryIds,
    livingPlaceIds,
    bornPlaceIds,
    checkedSearchType,
  }: any) => {
    let typeSearch = parseInt(checkedSearchType)
    const [searchType, setSearchType] = useState(typeSearch ? typeSearch : 1)
    const [success, setSuccess] = useState(false)
    const [error, setError] = useState(false)
    const [showModalGenre, setShowModalGenre] = useState(false)
    const [showModalSearch, setShowModalSearch] = useState(false)
    const [data, setData] = useState(paramSearchBox)
    const [genderList, setGenderList] = useState<string[]>(paramSearchBox?.genderList ?? [])
    const [tagIds, setTagIds] = useState(new Set(checkedIds))
    const [tagIdsAlliance, setTagIdsAlliance] = useState(new Set(checkedIds))
    const entries: [string, string][] = Object.entries(countryValue)
    const prefectureEtries: [string, string][] = Object.entries(prefectureValue)
    const [checkedLivingPlace, setCheckedLivingPlace] = useState(new Set<string>(livingPlaceIds))
    const [checkedLivingCountry, setCheckedLivingCountry] = useState(new Set<string>(livingCountryIds))
    const [checkedBirthPlace, setCheckedBirthPlace] = useState(new Set<string>(bornPlaceIds))
    const [checkedBirthCountry, setCheckedBirthCountry] = useState(new Set<string>())
    const [myArray, setMyArray] = useState<string[]>(['北海道', '神奈川県', '和歌山県', '山口県', '高知県', '鹿児島県'])

    const [keyword, setKeyword] = useState(queryKeyword)
    const handleInputChange = (keyword: any) => {
      setKeyword(keyword)
      onSearchParamChange(keyword)
    }

    const checkGenre = (id: number) => {
      const newTagIds = new Set(tagIds)
      if (newTagIds.has(id)) {
        newTagIds.delete(id)
      } else {
        newTagIds.add(id)
      }
      setTagIds(newTagIds)
    }
    const getListIdsByIndex = (index: number) => {
      if (index >= 0 && index < searchCastGenreValue.length) {
        return searchCastGenreValue[index].hasGenre.map((item: any) => item.id)
      }
      return []
    }
    const checkAllGenre = (index: number) => {
      const listIds = getListIdsByIndex(index)
      setTagIds((prevTagIds) => {
        const newTagIds = new Set(prevTagIds)
        if (checkMarkAllGenre(index)) {
          listIds.forEach((id: any) => {
            newTagIds.delete(id)
          })
        } else {
          listIds.forEach((id: any) => {
            if (!newTagIds.has(id)) {
              newTagIds.add(id)
            }
          })
        }
        return newTagIds
      })
    }
    const checkMarkAllGenre = (index: number) => {
      const newTagIds = new Set(tagIds)
      const markList = getListIdsByIndex(index)
      return markList.every((item: any) => newTagIds.has(item))
    }

    const changeSearchType = (id: any) => {
      setSearchType(id)
    }

    const checkGenreAlliance = (id: number) => {
      const newTagIds = new Set(tagIdsAlliance)
      if (newTagIds.has(id)) {
        newTagIds.delete(id)
      } else {
        newTagIds.add(id)
      }
      setTagIdsAlliance(newTagIds)
    }

    const checkAllGenreAlliance = () => {
      setTagIdsAlliance((prevTagIdsAlliance) => {
        const newTagIds = new Set(prevTagIdsAlliance)
        if (checkMarkAllGenreAlliance()) {
          genreTags.forEach((item: any) => {
            newTagIds.delete(item.id)
          })
        } else {
          genreTags.forEach((item: any) => {
            if (!newTagIds.has(item.id)) {
              newTagIds.add(item.id)
            }
          })
        }
        return newTagIds
      })
    }

    const checkAllGenreAllianceSubDomain = () => {
      setTagIdsAlliance((prevTagIdsAlliance) => {
        const newTagIds = new Set(prevTagIdsAlliance)
        if (checkMarkAllGenreAlliance()) {
          genreTagsBySubDomain.forEach((item: any) => {
            newTagIds.delete(item.id)
          })
        } else {
          genreTagsBySubDomain.forEach((item: any) => {
            if (!newTagIds.has(item.id)) {
              newTagIds.add(item.id)
            }
          })
        }
        return newTagIds
      })
    }

    const checkMarkAllGenreAlliance = () => {
      const newTagIds = new Set(tagIdsAlliance)
      return genreTags.every((item: any) => newTagIds.has(item.id))
    }

    const checkMarkAllGenreAllianceSubDomain = () => {
      const newTagIds = new Set(tagIdsAlliance)
      return genreTagsBySubDomain.every((item: any) => newTagIds.has(item.id))
    }

    const onSearch = () => {
      handleClickSearchLeft(searchType, Array.from(tagIds))
    }

    const clickCheckBoxGender = (gender: string) => {
      if (genderList?.includes(gender)) {
        setGenderList(genderList?.filter((item) => item !== gender))
      } else {
        setGenderList([...genderList, gender])
      }
    }

    useEffect(() => {
      if (!alliance) {
        handleChangeSearchLeft(searchType, Array.from(tagIds))
      } else {
        handleChangeSearchLeft(searchType, Array.from(tagIdsAlliance))
      }
    }, [searchType, tagIds, tagIdsAlliance])

    useEffect(() => {
      handleChangeSearchBox(data, genderList)
    }, [data, genderList])

    const checkLivingCountry = (livingCountry: string) => {
      const newcheckedLivingCountry = new Set(checkedLivingCountry)
      if (newcheckedLivingCountry.has(livingCountry)) {
        newcheckedLivingCountry.delete(livingCountry)
      } else {
        newcheckedLivingCountry.add(livingCountry)
      }
      setCheckedLivingCountry(newcheckedLivingCountry)
    }

    const checkLivingPlace = (livingPlace: string) => {
      const livingPlaces = new Set(checkedLivingPlace)
      if (livingPlaces.has(livingPlace)) {
        livingPlaces.delete(livingPlace)
      } else {
        livingPlaces.add(livingPlace)
      }
      setCheckedLivingPlace(livingPlaces)
    }

    const checkBirthCountry = (birthCountry: string) => {
      const newcheckedBirthCountry = new Set(checkedBirthCountry)
      if (newcheckedBirthCountry.has(birthCountry)) {
        newcheckedBirthCountry.delete(birthCountry)
      } else {
        newcheckedBirthCountry.add(birthCountry)
      }
      setCheckedBirthCountry(newcheckedBirthCountry)
    }

    const checkBirthPlace = (birthPlace: string) => {
      const newcheckedBirthPlace = new Set(checkedBirthPlace)
      if (newcheckedBirthPlace.has(birthPlace)) {
        newcheckedBirthPlace.delete(birthPlace)
      } else {
        newcheckedBirthPlace.add(birthPlace)
      }
      setCheckedBirthPlace(newcheckedBirthPlace)
    }

    useEffect(() => {
      if (!checkedLivingCountry.has('JP'))
        handleChangeSearchArea(Array.from(checkedLivingCountry), Array.from(checkedBirthPlace), [])
      else {
        handleChangeSearchArea(
          Array.from(checkedLivingCountry),
          Array.from(checkedBirthPlace),
          Array.from(checkedLivingPlace)
        )
      }
    }, [checkedLivingPlace, checkedLivingCountry, checkedBirthPlace])

    const pageChange = (path: any, profileCode: any) => {
      const castBijinProfile = path + profileCode
      window.open(castBijinProfile, '_blank')
    }

    const displayCastGenre = (castData: any) => {
      var castGenreText = ''
      for (var i = 0; i < castData?.castGenreIdList?.length; i++) {
        if (i == castData?.castGenreIdList.length - 1) {
          castGenreText += castGenreValue[castData?.castGenreIdList[i]]
        } else {
          castGenreText += castGenreValue[castData?.castGenreIdList[i]] + ' / '
        }
      }
      return castGenreText
    }

    const offerClick = (modelProfileCode: string, role: string) => {
      if (!role) {
        setTimeout(() => {
          window.location.pathname = '/client/login-form'
        }, 500)
      } else {
        setTimeout(() => {
          window.location.href = '/client/cast-offer?casts=' + modelProfileCode
        }, 500)
      }
    }
    const modelLikeClick = (modelId: any, role: any) => {
      if (!role) {
        setTimeout(() => {
          window.location.pathname = '/client/login-form'
        }, 500)
      } else {
        setTimeout(() => {
          addModelLike(modelId, 1)
        }, 500)
      }
    }

    const addModelLike = async (modelIds: any, statusValue: any) => {
      const res = await homeResource.updateModelLike(statusValue, modelIds)
      if (res?.status == 200) {
        setSuccess(true)
        setShowLoading(false)
      } else {
        setError(true)
        setShowLoading(false)
      }
    }

    return (
      <>
        {success && <AlertMessage open={success} onClose={() => setSuccess(false)} type="200" />}
        {error && <AlertMessage open={error} onClose={() => setError(false)} type="500" />}
        {showLoading && <LoadingModal show={showLoading} />}
        <div className={style['cast-search-result']}>
          <div className={style['cast-search-result__flex']}>
            <p className={style['cast-search-result__h']}>キャスト検索</p>
            <p className={style['cast-search-result__number']}>
              <span className={style['cast-search-result__number__big']}>
                {totalElements}
                <span className={style['cast-search-result__number__green']}>人</span>
              </span>
              が該当しました
            </p>
          </div>
          <div>
            {useSearchValue?.length > 0 && (
              <div className={style['cast-search-result__footer']}>
                <p className={style['cast-search-result__footer__h']}>検索結果：</p>
                <p className={style['cast-search-result__footer__text']}>
                  {useSearchValue.map((value: any, index: number) => (
                    <Fragment key={index}>
                      <span>{value}</span>
                      {index != useSearchValue?.length - 1 && <span>、</span>}
                    </Fragment>
                  ))}
                </p>
              </div>
            )}
          </div>
        </div>
        <div className={`${style['lp-search-box_inner']} ${style['sp']}`}>
          <div className={style['lp-search-box__box']}>
            <input
              type="text"
              value={keyword}
              onChange={(e) => handleInputChange(e.target.value)}
              className={style['lp-search-box__box--input']}
              placeholder="フリーワード検索・キャスト名・プロフィールコード・SNSユーザー名など"
            />
            <button
              className={style['lp-search-box__box--btn']}
              onClick={() => {
                onClickSearchBoxRight()
              }}
            ></button>
          </div>
          <div className={style['search-item-btn']}>
            <label
              className={style['search-item-btn__label']}
              style={{ marginBottom: '30px' }}
              onClick={() => setShowModalGenre(true)}
            >
              ジャンルからさがす
            </label>
            {showModalGenre && (
              <>
                <div className={style['search-item-btn__main']}>
                  <div className={style['search_conditions_modal__close']} onClick={() => setShowModalGenre(false)}>
                    <label>
                      <span>＜</span>閉じる
                    </label>
                  </div>
                  <div className={style['search-item']}>
                    <p
                      className={style['cast-search-area__fukidashi__h']}
                      style={{ marginBottom: '10px', paddingLeft: '20px' }}
                    >
                      ジャンルからさがす
                    </p>
                    <div style={{ padding: '10px' }}>
                      {!alliance && (
                        <>
                          {searchCastGenreValue.map((genre: any, index: number) => (
                            <div key={index} className={style['genre-row']}>
                              <div style={{ lineHeight: '40px', backgroundColor: '#faf8f5' }}>
                                <input
                                  type="checkbox"
                                  id={index.toString() + 'sp'}
                                  onChange={() => checkAllGenre(index)}
                                  checked={checkMarkAllGenre(index)}
                                />
                                <label
                                  className={style['cast-search-genre__fukidashi__title']}
                                  htmlFor={index.toString() + 'sp'}
                                  style={{ lineHeight: '40px', color: '#333' }}
                                >
                                  {genre.label}
                                </label>
                              </div>
                              <div
                                className={style['cast-search-genre__checkbox']}
                                style={{ display: 'flex', flexWrap: 'wrap' }}
                              >
                                {genre.hasGenre.map((tag: any, index: number) => (
                                  <div className={style['search-taglist__item']} key={index}>
                                    <div style={{ lineHeight: '40px' }}>
                                      <input
                                        type="checkbox"
                                        id={tag.id + 'sp'}
                                        onChange={() => checkGenre(tag.id)}
                                        checked={tagIds?.has(tag.id)}
                                      />
                                      <label style={{ padding: '5px 3px 6px 35px' }} htmlFor={tag.id + 'sp'}>
                                        {tag.label}
                                      </label>
                                    </div>
                                  </div>
                                ))}
                              </div>
                            </div>
                          ))}
                        </>
                      )}
                      {alliance && (
                        <>
                          <div
                            style={{
                              borderBottom: '1px solid #eeece5',
                              borderTop: '1px solid #eeece5',
                              paddingTop: '20px',
                            }}
                          >
                            <div className={style['cast-search-area__checkbox']} style={{ backgroundColor: '#faf8f5' }}>
                              <input
                                type="checkbox"
                                id={'checkAllSusumeSp'}
                                onChange={() => checkAllGenreAlliance()}
                                checked={checkMarkAllGenreAlliance()}
                              />
                              <label
                                htmlFor={'checkAllSusumeSp'}
                                className={style['cast-search-genre__fukidashi__title']}
                                style={{ lineHeight: '40px', color: '#333' }}
                              >
                                おすすめ
                              </label>
                            </div>
                            <div
                              className={style['cast-search-area__checkbox']}
                              style={{ display: 'flex', flexWrap: 'wrap', marginBottom: '10px' }}
                            >
                              {genreTags.map((tag: any, index: number) => (
                                <div className={style['search-taglist__item']} key={index}>
                                  <div style={{ lineHeight: '40px' }}>
                                    <input
                                      type="checkbox"
                                      id={tag.id + 'spAlliance'}
                                      onChange={() => checkGenreAlliance(tag.id)}
                                      checked={tagIdsAlliance.has(tag.id)}
                                    />
                                    <label
                                      htmlFor={tag.id + 'spAlliance'}
                                      className={style['search-refine__radiosq__item']}
                                    >
                                      {tag.name}
                                    </label>
                                  </div>
                                </div>
                              ))}
                            </div>
                          </div>
                          <div style={{ marginTop: '20px', borderBottom: '1px solid #eeece5' }}>
                            <div className={style['cast-search-area__checkbox']} style={{ backgroundColor: '#faf8f5' }}>
                              <input
                                type="checkbox"
                                id={'checkAllKanrenSp'}
                                onChange={() => checkAllGenreAllianceSubDomain()}
                                checked={checkMarkAllGenreAllianceSubDomain()}
                              />
                              <label
                                htmlFor={'checkAllKanrenSp'}
                                className={style['cast-search-genre__fukidashi__title']}
                                style={{ lineHeight: '40px', color: '#333' }}
                              >
                                関連するタグ
                              </label>
                            </div>
                            <div
                              className={style['cast-search-area__checkbox']}
                              style={{ display: 'flex', flexWrap: 'wrap' }}
                            >
                              {genreTagsBySubDomain.map((tag: any, index: number) => (
                                <div className={style['search-taglist__item']} key={index}>
                                  <div style={{ lineHeight: '40px' }}>
                                    <input
                                      type="checkbox"
                                      id={tag.id + 'spAlliance'}
                                      onChange={() => checkGenreAlliance(tag.id)}
                                      checked={tagIdsAlliance.has(tag.id)}
                                    />
                                    <label
                                      htmlFor={tag.id + 'spAlliance'}
                                      className={style['search-refine__radiosq__item']}
                                    >
                                      {tag.name}
                                    </label>
                                  </div>
                                </div>
                              ))}
                            </div>
                          </div>
                        </>
                      )}
                    </div>
                  </div>
                </div>
                <div className={style['search-genre-box__btn']}>
                  <div
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      height: '100%',
                      paddingLeft: '36px',
                      width: '93.7%',
                    }}
                  >
                    <ul style={{ display: 'flex', justifyContent: 'center' }}>
                      <li className={style['search-option__item']}>
                        <input
                          type="radio"
                          id="search-option01"
                          name="search-option-sp"
                          onChange={() => changeSearchType(1)}
                          checked={searchType === 1}
                        />
                        <label htmlFor="search-option01-sp" onClick={() => changeSearchType(1)}>
                          OR検索
                        </label>
                      </li>
                      <li className={style['search-option__item']}>
                        <input
                          type="radio"
                          id="search-option02-sp"
                          name="search-option-sp"
                          checked={searchType === 2}
                          onChange={() => changeSearchType(2)}
                        />
                        <label htmlFor="search-option02-sp" onClick={() => changeSearchType(2)}>
                          AND検索
                        </label>
                      </li>
                    </ul>
                    <div
                      style={{ cursor: 'pointer' }}
                      className={style['search-box__btn_link']}
                      onClick={() => {
                        onSearch()
                        setShowModalGenre(false)
                      }}
                    >
                      絞り込む
                    </div>
                  </div>
                </div>
              </>
            )}
          </div>
          <div className={style['search-item-btn']}>
            <label
              className={style['search-item-btn__label']}
              style={{ marginBottom: '30px' }}
              onClick={() => setShowModalSearch(true)}
            >
              さらに絞り込む
            </label>
            {showModalSearch && (
              <>
                <div className={style['search-item-btn__main']}>
                  <div className={style['search_conditions_modal__close']} onClick={() => setShowModalSearch(false)}>
                    <label>
                      <span>＜</span>閉じる
                    </label>
                    {/* sarani */}
                  </div>
                  <div className={style['search-item']}>
                    <p className={style['cast-search-area__fukidashi__h']}>年齢</p>
                    <div className={style['search-item__age']}>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={3}
                        value={data?.minAge != null ? data?.minAge : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, minAge: e.target.value }))}
                      />
                      <span className={style['search-item__age__text']}>歳 〜</span>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={3}
                        value={data?.maxAge != null ? data?.maxAge : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, maxAge: e.target.value }))}
                      />
                      <span className={style['search-item__age__text']}>歳</span>
                    </div>
                    <p className={style['cast-search-area__fukidashi__h']}>身長</p>
                    <div className={style['search-item__height']}>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={3}
                        value={data?.minHeight != null ? data?.minHeight : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, minHeight: e.target.value }))}
                      />
                      <span className={style['search-item__height__text']}>cm　〜</span>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={3}
                        value={data?.maxHeight != null ? data?.maxHeight : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, maxHeight: e.target.value }))}
                      />
                      <span className={style['search-item__height__text']}>cm</span>
                    </div>
                    <p className={style['cast-search-area__fukidashi__h']}>性別</p>
                    <div className={style['search-item__gender']}>
                      <input
                        type="checkbox"
                        id="male-sp"
                        checked={genderList?.includes('male')}
                        onChange={() => clickCheckBoxGender('male')}
                      />
                      <label
                        htmlFor="male-sp"
                        className={style['search-refine__radiosq__item']}
                        style={{ lineHeight: '31px' }}
                      >
                        男性
                      </label>
                      <input
                        type="checkbox"
                        id="female-sp"
                        checked={genderList?.includes('female')}
                        onChange={() => clickCheckBoxGender('female')}
                      />
                      <label
                        htmlFor="female-sp"
                        className={style['search-refine__radiosq__item']}
                        style={{ lineHeight: '31px' }}
                      >
                        女性
                      </label>
                      <input
                        type="checkbox"
                        id="extra-sp"
                        checked={genderList?.includes('extra')}
                        onChange={() => clickCheckBoxGender('extra')}
                      />
                      <label
                        htmlFor="extra-sp"
                        className={style['search-refine__radiosq__item']}
                        style={{ lineHeight: '31px' }}
                      >
                        その他
                      </label>
                    </div>
                    <p className={style['cast-search-area__fukidashi__h']}>Instagramフォロワー数</p>
                    <div className={style['search-item__social']}>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={9}
                        value={data?.minInstagramFollower != null ? data?.minInstagramFollower : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, minInstagramFollower: e.target.value }))}
                      />
                      <span className={style['search-item__social__text']}>人　〜</span>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={9}
                        value={data?.maxInstagramFollower != null ? data?.maxInstagramFollower : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, maxInstagramFollower: e.target.value }))}
                      />
                      <span className={style['search-item__social__text']}>人</span>
                    </div>
                    <p className={style['cast-search-area__fukidashi__h']}>Twitterフォロワー数</p>
                    <div className={style['search-item__social']}>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={9}
                        value={data?.minTwitterFollower != null ? data?.minTwitterFollower : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, minTwitterFollower: e.target.value }))}
                      />
                      <span className={style['search-item__social__text']}>人　〜</span>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={9}
                        value={data?.maxTwitterFollower != null ? data?.maxTwitterFollower : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, maxTwitterFollower: e.target.value }))}
                      />
                      <span className={style['search-item__social__text']}>人</span>
                    </div>
                    <p className={style['cast-search-area__fukidashi__h']}>TikTokフォロワー数</p>
                    <div className={style['search-item__social']}>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={9}
                        value={data?.minTiktokFollower != null ? data?.minTiktokFollower : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, minTiktokFollower: e.target.value }))}
                      />
                      <span className={style['search-item__social__text']}>人　〜</span>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={9}
                        value={data?.maxTiktokFollower != null ? data?.maxTiktokFollower : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, maxTiktokFollower: e.target.value }))}
                      />
                      <span className={style['search-item__social__text']}>人</span>
                    </div>
                    <p className={style['cast-search-area__fukidashi__h']}>YouTubeチャンネル登録者数</p>
                    <div className={style['search-item__social']}>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={9}
                        value={data?.minYoutubeFollower != null ? data?.minYoutubeFollower : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, minYoutubeFollower: e.target.value }))}
                      />
                      <span className={style['search-item__social__text']}>人　〜</span>
                      <input
                        className={style['lp-search-box__box--input']}
                        type="text"
                        maxLength={9}
                        value={data?.maxYoutubeFollower != null ? data?.maxYoutubeFollower : ''}
                        onChange={(e) => setData((pre: any) => ({ ...pre, maxYoutubeFollower: e.target.value }))}
                      />
                      <span className={style['search-item__social__text']}>人</span>
                    </div>
                    <p className={`${style['cast-search-area__fukidashi__h']} ${style['no-margin']}`}>
                      在住エリアからさがす
                    </p>
                    <input id="more-check1" className={style['cast-search-area__fukidashi__more']} type="checkbox" />
                    <label className={style['cast-search-area__fukidashi__title']} htmlFor="more-check1">
                      居住地国
                    </label>
                    <div className={style['cast-search-area__fukidashi__content']}>
                      <div
                        className={`${style['cast-search-area__checkbox']} ${style['cast-search-area__checkbox_1']}`}
                      >
                        {entries &&
                          entries.map(([key, value], index: number) => (
                            <Fragment key={index}>
                              <input
                                type="checkbox"
                                id={key + '在住+sp'}
                                onChange={() => checkLivingCountry(key)}
                                checked={checkedLivingCountry?.has(key)}
                              />
                              <label htmlFor={key + '在住+sp'} className={style['search-refine__radiosq__item']}>
                                {value}
                              </label>
                            </Fragment>
                          ))}
                      </div>
                    </div>
                    <div className={!checkedLivingCountry?.has('JP') ? `${style['disabled-li']}` : ''}>
                      <input id="more-check2" className={style['cast-search-area__fukidashi__more']} type="checkbox" />
                      <label className={style['cast-search-area__fukidashi__title']} htmlFor="more-check2">
                        在住都道府県
                      </label>
                      <div className={style['cast-search-area__fukidashi__content']}>
                        <div className={style['cast-search-area__checkbox']}>
                          {prefectureEtries &&
                            prefectureEtries.map(
                              ([key, value], index: number) =>
                                index != 0 && (
                                  <Fragment key={index}>
                                    <div
                                      className={`${style['cast-search-area__checkbox']} ${style['cast-search-area__checkbox_2']}`}
                                    >
                                      <input
                                        type="checkbox"
                                        id={value + '在住+sp'}
                                        onChange={() => checkLivingPlace(key)}
                                        checked={checkedLivingPlace?.has(key)}
                                      />
                                      <label
                                        htmlFor={value + '在住+sp'}
                                        className={style['search-refine__radiosq__item']}
                                      >
                                        {value}
                                      </label>
                                      <br />
                                    </div>
                                    {myArray.includes(value) && <br />}
                                  </Fragment>
                                )
                            )}
                        </div>
                      </div>
                    </div>
                    <p className={`${style['cast-search-area__fukidashi__h']} ${style['no-margin']}`}>
                      出身エリアからさがす
                    </p>
                    <input id="more-check3" className={style['cast-search-area__fukidashi__more']} type="checkbox" />
                    <label className={style['cast-search-area__fukidashi__title']} htmlFor="more-check3">
                      出身都道府県
                    </label>
                    <div className={style['cast-search-area__fukidashi__content']}>
                      <div className={style['cast-search-area__checkbox']}>
                        {prefectureEtries &&
                          prefectureEtries.map(
                            ([key, value], index: number) =>
                              index != 0 && (
                                <Fragment key={index}>
                                  <div
                                    className={`${style['cast-search-area__checkbox']} ${style['cast-search-area__checkbox_2']}`}
                                  >
                                    <input
                                      type="checkbox"
                                      id={value + '出身+sp'}
                                      onChange={() => checkBirthPlace(key)}
                                      checked={checkedBirthPlace?.has(key)}
                                    />
                                    <label
                                      htmlFor={value + '出身+sp'}
                                      className={style['search-refine__radiosq__item']}
                                    >
                                      {value}
                                    </label>
                                    <br />
                                  </div>
                                  {myArray.includes(value) && <br />}
                                </Fragment>
                              )
                          )}
                      </div>
                    </div>
                  </div>
                </div>
                <div className={style['search-box__btn']}>
                  <div
                    className={style['search-box__btn_link']}
                    onClick={() => {
                      onSearch()
                      setShowModalSearch(false)
                    }}
                  >
                    絞り込む
                  </div>
                </div>
              </>
            )}
          </div>
        </div>
        <div className={`${style['lp-search-purpose-list-pd']} ${style['list-pulldown']}`}>
          <select
            style={{ fontSize: '16px' }}
            onChange={(e) => {
              handleChangeTab(e.target.value)
            }}
          >
            <option value="priority" selected={activedTab === 'priority'}>
              おすすめ
            </option>
            <option value="name" selected={activedTab === 'name'}>
              あいうえお
            </option>
            <option value="instagram" selected={activedTab === 'instagram'}>
              Instagram
            </option>
            <option value="twitter" selected={activedTab === 'twitter'}>
              Twitter
            </option>
            <option value="tiktok" selected={activedTab === 'tiktok'}>
              TikTok
            </option>
            <option value="youtube" selected={activedTab === 'youtube'}>
              YouTube
            </option>
            <option value="otherwebsite" selected={activedTab === 'otherwebsite'}>
              その他 ウェブサイト
            </option>
          </select>
        </div>
        {castData?.totalElements > 0 && (
          <>
            <ul className={style['cast-search-list']}>
              {castData?.content?.map((cast: any, index: number) => (
                <li className={style['cast-search-list__card']} key={index}>
                  <div className={style['cast-search-list__card__pic']}>
                    <div
                      className={`${style['cast-search-list__card__icon']} ${style['usrimg_c']}`}
                      style={{
                        cursor: 'pointer',
                        backgroundImage: `url(${changeUrlImageToIcon(cast?.bmsImageHash1)})`,
                      }}
                      onClick={() => pageChange('/profile/', cast?.profileCode)}
                    >
                      {cast?.logo != null && cast?.logo.castGenreImage === null && (
                        <div
                          className={style['cast-search-list__card__production']}
                          style={{ backgroundImage: `url('/images/FE/client/search/prod-noimage.png')` }}
                        ></div>
                      )}
                      {cast?.logo != null && cast?.logo.castGenreImage !== null && (
                        <div
                          className={style['cast-search-list__card__production']}
                          style={{
                            backgroundImage: `url('/uploaded/castlist/${cast?.logo.tagCastListId}/${cast?.logo.castGenreImage}')`,
                          }}
                        ></div>
                      )}
                    </div>
                  </div>
                  <div className={style['cast-search-list__card__main']}>
                    <a
                      href={`/profile/${cast?.profileCode}`}
                      className={style['cast-search-list__card__name']}
                      target="_blank"
                      rel="noreferrer"
                    >
                      {cast?.name}
                    </a>
                    {cast?.catchCopy != null && (
                      <p className={style['cast-search-list__card__catch']}>{cast?.catchCopy}</p>
                    )}
                    <p className={style['cast-search-list__card__genre']}>
                      {prefectureValue[cast?.currentPrefecturesId]} / {displayCastGenre(cast)}
                    </p>
                    <p className={style['cast-search-list__card__profile']}>
                      {castData?.currentPrefecturesId != 0 && (
                        <span>{prefectureValue[castData?.currentPrefecturesId]}</span>
                      )}
                      {castData?.currentPrefecturesId == 0 && <span>{''}</span>}
                      {castData?.country && <span>{countryValue[castData?.country]}</span>}
                      {castData?.birthdate != null && <span>{calcAge(castData?.birthdate)}</span>}
                      {castData?.birthdate == null && <span>{'---'}</span>}
                      {castData?.height > 0 && <span>{castData?.height} cm</span>}
                      {castData?.height == 0 && <span>{'---'}</span>}
                      {castData?.gender != null && <span>{genderJa(castData?.gender)}</span>}
                      {castData?.gender == null && <span>{'---'}</span>}
                    </p>
                    <p className={style['cast-search-list__card__birthplace']}>
                      出身：
                      {castData?.prefectureId != 0 && <span>{getBirthplace(castData?.prefectureId)}</span>}
                      {castData?.prefectureId == 0 && <span>{''}</span>}
                    </p>
                    <ul className={style['cast-search-list__sidesns']}>
                      {cast?.twitterFollowerCount != null && cast?.twitterName != null && cast?.twitterName != '' && (
                        <li
                          className={`${style['cast-search-list__sidesns__item']} ${style['on']} ${style['twitter']}`}
                        >
                          <a href={`https://twitter.com/${cast?.twitterName}`} target="_blank" rel="noreferrer">
                            {cast?.twitterFollowerCount.toLocaleString()}
                          </a>
                        </li>
                      )}
                      {(cast?.twitterFollowerCount == null || cast?.twitterName == null || cast?.twitterName == '') && (
                        <li className={`${style['cast-search-list__sidesns__item']} ${style['twitter']}`}>なし</li>
                      )}
                      {cast?.instagramFollowerCount != null &&
                        cast?.instagramAccount != null &&
                        cast?.instagramAccount != '' && (
                          <li
                            className={`${style['cast-search-list__sidesns__item']} ${style['on']} ${style['instagram']}`}
                          >
                            <a
                              target="_blank"
                              rel="noreferrer"
                              href={`https://www.instagram.com/${cast?.instagramAccount}`}
                            >
                              {cast?.instagramFollowerCount.toLocaleString()}
                            </a>
                          </li>
                        )}
                      {(cast?.instagramFollowerCount == null ||
                        cast?.instagramAccount == null ||
                        cast?.instagramAccount == '') && (
                        <li
                          className={`${style['cast-search-list__sidesns__item']} ${style['instagram']}`}
                          ng-bind="'なし'"
                        >
                          なし
                        </li>
                      )}
                      {cast?.youtubeChannelUrl != null &&
                        cast?.youtubeChannelUrl != '' &&
                        cast?.youtubeChannelRegisteredCount != null && (
                          <li
                            className={`${style['cast-search-list__sidesns__item']} ${style['on']} ${style['youtube']}`}
                          >
                            <a href={`${cast?.youtubeChannelUrl}`} target="_blank" rel="noreferrer">
                              {cast?.youtubeChannelRegisteredCount.toLocaleString()}
                            </a>
                          </li>
                        )}
                      {(cast?.youtubeChannelRegisteredCount == null ||
                        cast?.youtubeChannelUrl == null ||
                        cast?.youtubeChannelUrl == '') && (
                        <li className={`${style['cast-search-list__sidesns__item']} ${style['youtube']}`} ng-if="">
                          なし
                        </li>
                      )}
                      {cast?.tiktokUserId != null && cast?.tiktokUserId != '' && cast?.tiktokFollowerCount != null && (
                        <li className={`${style['cast-search-list__sidesns__item']} ${style['on']} ${style['tiktok']}`}>
                          <a href={`https://www.tiktok.com/@${cast?.tiktokUserId}`} target="_blank" rel="noreferrer">
                            {cast?.tiktokFollowerCount.toLocaleString()}
                          </a>
                        </li>
                      )}
                      {(cast?.tiktokFollowerCount == null ||
                        cast?.tiktokUserId == null ||
                        cast?.tiktokUserId == '') && (
                        <li className={`${style['cast-search-list__sidesns__item']} ${style['tiktok']}`}>なし</li>
                      )}
                    </ul>
                    <ul className={style['cast-search-list__sidesns']}>
                      {getCountExtendWebsites(cast?.extendWebsiteUrls) > 0 &&
                        cast?.extendWebsiteUrls.split(',').map((url: string, index: number) => (
                          <li
                            key={index}
                            style={{
                              background: `url(https://www.google.com/s2/favicons?domain=${getExtendWebsiteUrls(
                                cast?.extendWebsiteUrls,
                                index
                              )}) no-repeat left 1px center/16px auto`,
                            }}
                            className={`${style['cast-search-list__sidesns__item']} ${style['on']}`}
                          >
                            <a
                              href={getExtendWebsiteUrls(cast?.extendWebsiteUrls, index)}
                              target="_blank"
                              rel="noreferrer"
                            >
                              {getExtendWebsiteFollowerCounts(
                                cast?.extendWebsiteFollowerCounts,
                                index
                              ).toLocaleString()}
                            </a>
                          </li>
                        ))}
                    </ul>
                  </div>
                  <div className={style['cast-search-list__card__btn-area']}>
                    <div
                      className={`${style['cast-search-list__card__btn']} ${style['cast-search-list__card__btn--green']}`}
                    >
                      <div
                        className={style['cast-search-list__card__btn_link']}
                        onClick={() => {
                          offerClick(cast?.profileCode, dataUser?.role)
                        }}
                      >
                        仕事を依頼する
                      </div>
                    </div>
                    <div
                      className={`${style['cast-search-list__card__btn']} ${style['cast-search-list__card__btn--white']}`}
                    >
                      <div
                        className={style['cast-search-list__card__btn_link']}
                        onClick={() => {
                          modelLikeClick(cast?.userId, dataUser?.role)
                        }}
                      >
                        お気に入りに追加
                      </div>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
            <div className={style['paginate-box']}>
              <div className={style['paginate-result']}>
                <Paginate
                  currentPage={currentPage + 1}
                  totalPage={castData?.totalPages}
                  onChangePage={(page: number) => {
                    handleChangePage(page - 1)
                  }}
                  customCurrentClass={paginateStyle.custom_current}
                />
              </div>
              <div className={style['search-result__caption']}>
                <span>{`${castData?.totalElements}件中 ${castData?.numberOfElements}件表示`}</span>
              </div>
            </div>
          </>
        )}
        {!alliance && (
          <>
            <div style={{ backgroundColor: '#fafafa' }}>
              <div style={{ paddingTop: '35px', marginTop: '17px', marginLeft: '31px' }}>
                <div className={style['cast-search-link']}>
                  <span className={style['cast-search-link__header']}>こだわり検索</span>
                  <a
                    className={style['cast-search-link__button']}
                    onClick={() => {
                      onSearchLink()
                    }}
                  >
                    タレント・有名人から探す
                  </a>
                  <a className={style['cast-search-link__button']} href="/collaboration/productionform/productionlist">
                    提携プロダクション一覧
                  </a>
                  <a className={style['cast-search-link__button']} href="/category">
                    キャストジャンル一覧
                  </a>
                </div>
                <div className={style['cast-search-link']}>
                  <span className={style['cast-search-link__header']}>お気軽にお問合せください</span>
                  <div style={{ marginTop: '20px', paddingRight: '38px' }}>
                    <a className={style['cast-search-refer-link__button']} href="/client/advertisement">
                      CM・広告
                    </a>
                    <span> ｜</span>
                    <a className={style['cast-search-refer-link__button']} href="/client/media">
                      テレビ・ラジオ番組
                    </a>
                    <span> ｜</span>
                    <a className={style['cast-search-refer-link__button']} href="/client/lecture">
                      講演会・特別講師
                    </a>
                    <span> ｜</span>
                    <a className={style['cast-search-refer-link__button']} href="/client/event">
                      イベント・催事
                    </a>
                    <span> ｜</span>
                    <a className={style['cast-search-refer-link__button']} href="/client/sns-marketing">
                      SNSマーケティング
                    </a>
                    <span> ｜</span>
                    <a className={style['cast-search-refer-link__button']} href="/client/youtuber">
                      ユーチューバータイアップ
                    </a>
                    <span> ｜</span>
                    <a className={style['cast-search-refer-link__button']} href="/client/audition">
                      オーディション
                    </a>
                    <span> ｜</span>
                    <a className={style['cast-search-refer-link__button']} href="/client/gather-people">
                      {' '}
                      集客・動員
                    </a>
                  </div>
                </div>
                <div className={style['cast-search-link']} style={{ margin: '0px auto', width: '279px' }}>
                  <a href="/simulator">
                    <div className={style['simulator-image']}></div>
                  </a>
                  <br />
                  <a href="/promotion/lecture/">
                    <div className={style['lecture-image']}></div>
                  </a>
                  <br />
                  <a target="_blank" rel="noreferrer" href="https://guide.cloudcasting.jp/document/">
                    <div className={style['package-image']}></div>
                  </a>
                </div>
              </div>
            </div>
          </>
        )}

        {castData?.totalElements == 0 && (
          <>
            <div className={style['lp-search-none']}>
              <div className={style['lp-search-none__icon']}>
                <Image src="/images/FE/client/search/icon_search_none.png" alt="" width={53} height={53} />
              </div>

              <p className={style['lp-search-none__catch']}>該当するキャストは０人です</p>
              <p className={style['lp-search-none__text']}>検索条件を指定し直して、再度検索をしてください。</p>
              <a href="/contact/" className={style['lp-search-none__back']} target="_blank">
                お探しのキャストが見つからない場合も、
                <br />
                お気軽にお問い合わせください。
              </a>
            </div>
          </>
        )}
      </>
    )
  }
)

SearchBoxRightMobile.displayName = 'SearchBoxRightMobile'
export default SearchBoxRightMobile
