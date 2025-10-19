import style from './style/searchLeft.module.css'
import React, { useState, Fragment, useEffect } from 'react'
import { searchCastGenreValue } from '../../../../utils/jobConstant'

const SearchLeft = React.memo(
  ({
    checkedSearchType,
    checkedIds,
    tagList,
    alliance,
    genreTags,
    genreTagsBySubDomain,
    handleChangeSearchLeft,
    handleClickSearchLeft,
  }: any) => {
    let typeSearch = parseInt(checkedSearchType)
    const [searchType, setSearchType] = useState(typeSearch ? typeSearch : 1)
    const [tagIds, setTagIds] = useState(new Set(checkedIds))
    const [tagIdsAlliance, setTagIdsAlliance] = useState(new Set(checkedIds))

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
        if (checkMarkAllGenreAllianceSubDomain()) {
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

    useEffect(() => {
      if (!alliance) {
        handleChangeSearchLeft(searchType, Array.from(tagIds))
      } else {
        handleChangeSearchLeft(searchType, Array.from(tagIdsAlliance))
      }
    }, [searchType, tagIds, tagIdsAlliance])

    return (
      <div className={style['cast-search-area']}>
        <div className={style['cast-search-area__inner']}>
          <p className={style['cast-search-area__search']}>
            <span>ジャンル</span>からさがす
          </p>
          <div className={style['cast-search-area__search-result']}>
            <p className={style['cast-search-area__search-result__text']} style={{ minHeight: '50px' }}>
              {tagList?.map((tagName: any, index: number) => (
                <Fragment key={index}>
                  <span style={{ fontSize: '14px' }}>{tagName}</span>
                  {index != tagList.length - 1 && <span>　</span>}
                </Fragment>
              ))}
            </p>
            <div
              className={`${style['cast-search-area__fukidashi']} ${style['cast-search-area__fukidashi--resident']}`}
            >
              <p
                className={`${style['cast-search-area__fukidashi__h']} ${style['no-margin-bottom']}`}
                style={{ paddingLeft: '20px' }}
              >
                ジャンルからさがす
              </p>
              <div className={`${style['scroll-area']} ${alliance ? style['height-450'] : ''}`}>
                <table className={style['table']}>
                  {!alliance && (
                    <>
                      {searchCastGenreValue.map((genre: any, index: number) => (
                        <div key={index} className={style['genre-row']}>
                          <th className={`${style['cast-search-area__fukidashi__title']} ${style['th']}`}>
                            <input
                              type="checkbox"
                              id={index.toString()}
                              onChange={() => checkAllGenre(index)}
                              checked={checkMarkAllGenre(index)}
                            />
                            <label
                              htmlFor={index.toString()}
                              className={style['search-refine__radiosq__item']}
                              style={{ fontWeight: 'bold', color: '#333' }}
                            >
                              {genre.label}
                            </label>
                          </th>
                          <td className={`${style['cast-search-area__checkbox']} ${style['td']}`}>
                            {genre.hasGenre.map((tag: any, index: number) => (
                              <div className={style['search-taglist__item']} key={index}>
                                <div style={{ lineHeight: '40px' }}>
                                  <input
                                    type="checkbox"
                                    id={tag.id}
                                    onChange={() => checkGenre(tag.id)}
                                    checked={tagIds.has(tag.id)}
                                  />
                                  <label htmlFor={tag.id} className={style['search-refine__radiosq__item']}>
                                    {tag.label}
                                  </label>
                                </div>
                              </div>
                            ))}
                          </td>
                        </div>
                      ))}
                    </>
                  )}

                  {alliance && (
                    <>
                      <div className={style['genre-row']}>
                        <th className={`${style['cast-search-area__fukidashi__title']} ${style['th']}`}>
                          <input
                            type="checkbox"
                            id={'checkAllSusume'}
                            onChange={() => checkAllGenreAlliance()}
                            checked={checkMarkAllGenreAlliance()}
                          />
                          <label
                            htmlFor={'checkAllSusume'}
                            className={style['search-refine__radiosq__item']}
                            style={{ fontWeight: 'bold', color: '#333' }}
                          >
                            おすすめ
                          </label>
                        </th>
                        <td className={style['cast-search-area__checkbox']}>
                          {genreTags.map((tag: any, index: number) => (
                            <div className={style['search-taglist__item']} key={index}>
                              <div style={{ lineHeight: '40px' }}>
                                <input
                                  type="checkbox"
                                  id={tag.id}
                                  onChange={() => checkGenreAlliance(tag.id)}
                                  checked={tagIdsAlliance.has(tag.id)}
                                />
                                <label htmlFor={tag.id} className={style['search-refine__radiosq__item']}>
                                  {tag.name}
                                </label>
                              </div>
                            </div>
                          ))}
                        </td>
                      </div>
                      <div className={style['genre-row']}>
                        <th className={`${style['cast-search-area__fukidashi__title']} ${style['th']}`}>
                          <input
                            type="checkbox"
                            id={'checkAllKanren'}
                            onChange={() => checkAllGenreAllianceSubDomain()}
                            checked={checkMarkAllGenreAllianceSubDomain()}
                          />
                          <label
                            htmlFor={'checkAllKanren'}
                            className={style['search-refine__radiosq__item']}
                            style={{ fontWeight: 'bold', color: '#333' }}
                          >
                            関連するタグ
                          </label>
                        </th>
                        <td className={style['cast-search-area__checkbox']}>
                          {genreTagsBySubDomain.map((tag: any, index: number) => (
                            <div className={style['search-taglist__item']} key={index}>
                              <div style={{ lineHeight: '40px' }}>
                                <input
                                  type="checkbox"
                                  id={tag.id}
                                  onChange={() => checkGenreAlliance(tag.id)}
                                  checked={tagIdsAlliance.has(tag.id)}
                                />
                                <label htmlFor={tag.id} className={style['search-refine__radiosq__item']}>
                                  {tag.name}
                                </label>
                              </div>
                            </div>
                          ))}
                        </td>
                      </div>
                    </>
                  )}
                </table>
              </div>
              <div className={style['bottom-area']}>
                <div style={{ display: 'flex', justifyContent: 'center', marginBottom: '10px' }}>
                  <li className={style['search-option__item']}>
                    <input
                      type="radio"
                      id="search-option01"
                      name="search-option"
                      onChange={() => changeSearchType(1)}
                      checked={searchType === 1}
                    />
                    <label
                      htmlFor="search-option01"
                      onClick={() => changeSearchType(1)}
                      className={style['option-text']}
                    >
                      OR検索
                    </label>
                  </li>
                  <li className={style['search-option__item']}>
                    <input
                      type="radio"
                      id="search-option02"
                      name="search-option"
                      checked={searchType === 2}
                      onChange={() => changeSearchType(2)}
                    />
                    <label
                      htmlFor="search-option02"
                      onClick={() => changeSearchType(2)}
                      className={style['option-text']}
                    >
                      AND検索
                    </label>
                  </li>
                </div>
                <div className={style['search-box__btn']}>
                  <div
                    style={{ cursor: 'pointer' }}
                    className={style['search-box__btn_link']}
                    onClick={() => onSearch()}
                  >
                    絞り込む
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    )
  }
)

SearchLeft.displayName = 'SearchLeft'
export default SearchLeft
