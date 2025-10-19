import { GetServerSideProps, NextPage } from 'next'
import { useEffect, useState, useCallback } from 'react'
import React from 'react'
import adminResource from 'services/adminResource'
import clientResource from 'services/clientResource'
import allianceRecource from 'services/allianceResource'
import LayoutHome from '~/client/common/LayoutHome'
import TopPage from './topPage'
import LoginModal from './loginModal'
import style from './style/style.module.css'
import SearchLeft from './searchLeft'
import SearchBox from './searchBox'
import SearchArea from './searchArea'
import SearchLink from './searchLink'
import homeResource from 'services/homeResource'
import SearchBoxRight from './searchBoxRight'
import SearchSort from './searchSort'
import SearchList from './searchList'
import AlertMessage from './alertMessage'
import SearchBoxRightMobile from './searchBoxRightMobile'
import {
  defaultSearchParam,
  getUseSearchValue,
  hasValue,
  getTagList,
  getLivingPlace,
  getBornPlace,
  scrollToTopSmooth,
  encodeQuery,
  getNamesByIds,
  convertStringToArray,
  convertStringToArrayNumber,
  getData,
} from '../../../../utils/jobConstant'
import LoadingModal from '~/common/Loading/LoadingModal'
import { useRouter } from 'next/router'
import useCast from '../../../../hooks/useCast'
import { serialize } from 'cookie'

const SearchPage: NextPage = ({
  dataUser,
  isLogin,
  isAllianceLogin,
  client,
  castCount,
  alliance,
  genreTags,
  genreTagsBySubDomain,
  checkLoginAlliance,
}: any) => {
  const { getCastData, castData } = useCast()

  const [fetchStatus, setFetchStatus] = useState(false)
  const [useSearchValue, setUseSearchValue] = useState<string[]>([])
  const [error, setError] = useState(false)

  const [tagList, setTagList] = useState<string[]>([])
  const [livingPlace, setLivingPlace] = useState<string[]>([])
  const [bornPlace, setBornPlace] = useState<string[]>([])
  const [showLoading, setShowLoadingStatus] = useState(true)
  const [loginModal, setLoginModal] = useState(false)
  const [isScrolled, setIsScrolled] = useState(false)
  const [screenWidth, setScreenWidth] = useState(1024)
  const [urlStatus, setUrlStatus] = useState(false)
  const router = useRouter()
  const queryParameter = router.query
  const [searchParam, setSearchParam] = useState<any>(getData(queryParameter))
  const [currentPage, setCurrentPage] = useState(queryParameter?.number ?? 0)
  const [paramSearchBox, setParamSearchBox] = useState({
    minAge: queryParameter?.minAge ?? null,
    maxAge: queryParameter?.maxAge ?? null,
    minHeight: queryParameter?.minHeight ?? null,
    maxHeight: queryParameter?.maxHeight ?? null,
    minInstagramFollower: queryParameter?.minInstagramFollower ?? null,
    maxInstagramFollower: queryParameter?.maxInstagramFollower ?? null,
    minTwitterFollower: queryParameter?.minTwitterFollower ?? null,
    maxTwitterFollower: queryParameter?.maxTwitterFollower ?? null,
    minTiktokFollower: queryParameter?.minTiktokFollower ?? null,
    maxTiktokFollower: queryParameter?.maxTiktokFollower ?? null,
    minYoutubeFollower: queryParameter?.minYoutubeFollower ?? null,
    maxYoutubeFollower: queryParameter?.maxYoutubeFollower ?? null,
    genderList: queryParameter?.genderList ? convertStringToArray(queryParameter.genderList) : null,
  })

  useEffect(() => {
    function handleResize() {
      if (typeof window !== 'undefined') {
        setScreenWidth(window.innerWidth)
      }
    }
    handleResize()
    window.addEventListener('resize', handleResize)
    return () => {
      window.removeEventListener('resize', handleResize)
    }
  }, [])

  useEffect(() => {
    if (urlStatus) {
      updateUrl(searchParam)
    }
    getCastData(
      searchParam,
      () => {
        setUrlStatus(false)
        setUseSearchValue(
          getUseSearchValue(searchParam, alliance, getNamesByIds(searchParam.tags, genreTagsBySubDomain))
        )
        setShowLoading(false)
        setLivingPlace(getLivingPlace(searchParam))
        setBornPlace(getBornPlace(searchParam))
      },
      () => {
        setShowLoading(false)
        setError(true)
      }
    )
    if (!alliance) {
      setTagList(getTagList(searchParam))
    }
    if (alliance) setTagList(getNamesByIds(searchParam.tags, genreTagsBySubDomain))
  }, [fetchStatus])

  const handleScroll = useCallback(() => {
    if (window.scrollY == 0) {
      setIsScrolled(false)
    } else {
      setIsScrolled(true)
    }
  }, [])

  useEffect(() => {
    window.addEventListener('scroll', handleScroll)
    return () => {
      window.removeEventListener('scroll', handleScroll)
    }
  }, [handleScroll])

  const updateFetchStatus = () => {
    setShowLoading(true)
    setFetchStatus((prevFetchStatus) => !prevFetchStatus)
  }

  const setShowLoading = (status: boolean) => {
    setShowLoadingStatus(status)
  }

  const handleChangePage = useCallback((page: any) => {
    setSearchParam((prevSearchParam: any) => ({
      ...prevSearchParam,
      pageNumber: page,
    }))
    setUrlStatus(true)
    setCurrentPage(page)
    updateFetchStatus()
  }, [])

  const handleChangeSearchBox = useCallback((param: any, genderList: any) => {
    setSearchParam((pre: any) => ({
      ...pre,
      minAge: hasValue(param?.minAge) ? param?.minAge : null,
      maxAge: hasValue(param?.maxAge) ? param?.maxAge : null,
      minHeight: hasValue(param?.minHeight) ? param?.minHeight : null,
      maxHeight: hasValue(param?.maxHeight) ? param?.maxHeight : null,
      minInstagramFollower: hasValue(param?.minInstagramFollower) ? param?.minInstagramFollower : null,
      maxInstagramFollower: hasValue(param?.maxInstagramFollower) ? param?.maxInstagramFollower : null,
      minTwitterFollower: hasValue(param?.minTwitterFollower) ? param?.minTwitterFollower : null,
      maxTwitterFollower: hasValue(param?.maxTwitterFollower) ? param?.maxTwitterFollower : null,
      minTiktokFollower: hasValue(param?.minTiktokFollower) ? param?.minTiktokFollower : null,
      maxTiktokFollower: hasValue(param?.maxTiktokFollower) ? param?.maxTiktokFollower : null,
      minYoutubeFollower: hasValue(param?.minYoutubeFollower) ? param?.minYoutubeFollower : null,
      maxYoutubeFollower: hasValue(param?.maxYoutubeFollower) ? param?.maxYoutubeFollower : null,
      genderList: genderList?.length > 0 ? [...genderList] : null,
    }))
  }, [])

  const handleClickSearchBox = useCallback(() => {
    setSearchParam((pre: any) => ({
      ...pre,
      pageNumber: 0,
    }))
    setUrlStatus(true)
    setCurrentPage(0)
    updateFetchStatus()
  }, [])

  const handleChangeSearchLeft = useCallback((searchType: any, tagIds: any) => {
    setSearchParam((pre: any) => ({
      ...pre,
      tags: tagIds,
      searchType: searchType,
    }))
  }, [])

  const handleClickSearchLeft = useCallback(() => {
    setSearchParam((pre: any) => ({
      ...pre,
      pageNumber: 0,
    }))
    setUrlStatus(true)
    setCurrentPage(0)
    updateFetchStatus()
  }, [])

  const handleClickSearchArea = useCallback(() => {
    setSearchParam((pre: any) => ({
      ...pre,
      pageNumber: 0,
    }))
    setUrlStatus(true)
    setCurrentPage(0)
    updateFetchStatus()
  }, [])

  const handleChangeSearchArea = useCallback(
    (countryList: any, bornPrefectureList: any, currentPrefectureList: any) => {
      setSearchParam((pre: any) => ({
        ...pre,
        countryList: countryList.length > 0 ? countryList : null,
        bornPrefectureList: bornPrefectureList.length > 0 ? bornPrefectureList : null,
        currentPrefectureList: currentPrefectureList.length > 0 ? currentPrefectureList : null,
      }))
    },
    []
  )

  const handleChangeTab = useCallback((tabName: any) => {
    setSearchParam((pre: any) => ({
      ...pre,
      sortColumn: tabName,
      order: tabName == 'name' ? 'asc' : 'desc',
    }))
    setUrlStatus(true)
    updateFetchStatus()
  }, [])

  const onSearchLink = useCallback(() => {
    setSearchParam({
      ...defaultSearchParam,
      tags: [553],
    })
    setUrlStatus(true)
    updateFetchStatus()
  }, [])

  const handleSearchParamChange = useCallback((keyword: any) => {
    setSearchParam((pre: any) => ({
      ...pre,
      keyword: hasValue(keyword) ? keyword : null,
    }))
  }, [])

  const onClickSearchBoxRight = useCallback(() => {
    setSearchParam((pre: any) => ({
      ...pre,
      pageNumber: 0,
    }))
    setCurrentPage(0)
    setUrlStatus(true)
    updateFetchStatus()
  }, [])

  const updateUrl = (params: any) => {
    const newSearchParams = encodeQuery(params)
    router.push({
      pathname: router.pathname,
      search: `?${newSearchParams}`,
    }, undefined, { shallow: true })
  }

  return (
    <>
      {error && <AlertMessage open={error} onClose={() => setError(false)} type="400" />}
      <LayoutHome
        isAllianceLogin={isAllianceLogin}
        islogin={isLogin}
        castCount={castCount}
        client={client}
        alliance={alliance}
        isHomeSearch={true}
        title="キャスト検索｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING"
        description="モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING キャストの一覧を掲載しております。14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。"
        metaName="Keywords"
        metaContent="モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,講師,講演会"
      >
        <div className={style['container']}>
          <div
            style={{
              height: isLogin || alliance ? '62px' : '130px',
              borderBottom: '1px solid #ddd',
              background: '#f6f6f9',
            }}
            className={`${style['pc']}`}
          ></div>
          <div
            style={{
              height: isLogin || alliance ? '62px' : '0px',
              borderBottom: '1px solid #ddd',
              background: '#f6f6f9',
            }}
            className={`${style['sp']}`}
          ></div>
          <TopPage openModal={() => setLoginModal(true)} isLogin={isLogin} checkLoginAlliance={isAllianceLogin} />
          {loginModal && (
            <LoginModal open={loginModal} onClose={() => setLoginModal(false)} screenWidth={screenWidth} />
          )}
          <div className={style['cast-search']}>
            <div className={`${style['cast-search__l-inner']} ${style['pc']}`}>
              <SearchLeft
                checkedSearchType={queryParameter.search}
                checkedIds={convertStringToArrayNumber(queryParameter.tags)}
                handleChangeSearchLeft={handleChangeSearchLeft}
                handleClickSearchLeft={handleClickSearchLeft}
                tagList={tagList}
                alliance={alliance}
                genreTags={genreTags}
                genreTagsBySubDomain={genreTagsBySubDomain}
              />
              <SearchBox
                handleClickSearchBox={handleClickSearchBox}
                handleChangeSearchBox={handleChangeSearchBox}
                paramSearchBox={paramSearchBox}
              />
              <SearchArea
                livingPlace={livingPlace}
                bornPlace={bornPlace}
                livingCountryIds={convertStringToArray(queryParameter.countryList)}
                livingPlaceIds={convertStringToArray(queryParameter.currentPrefectureList)}
                bornPlaceIds={convertStringToArray(queryParameter.bornPrefectureList)}
                handleChangeSearchArea={handleChangeSearchArea}
                handleClickSearchArea={handleClickSearchArea}
              />
              {!alliance && <SearchLink onSearchLink={onSearchLink} />}
            </div>
            <div className={`${style['cast-search__r-inner']}`}>
              {screenWidth > 768 && (
                <>
                  <SearchBoxRight
                    queryKeyword={queryParameter?.keyword ?? null}
                    totalElements={castData?.totalElements}
                    useSearchValue={useSearchValue}
                    onSearchParamChange={handleSearchParamChange}
                    onClickSearchBoxRight={onClickSearchBoxRight}
                  />
                  <SearchSort handleChangeTab={handleChangeTab} activedTab={queryParameter?.sortColumn ?? 'priority'} />
                  <SearchList
                    castData={castData}
                    handleChangePage={handleChangePage}
                    dataUser={dataUser}
                    currentPage={currentPage}
                  />
                  {showLoading && <LoadingModal show={showLoading} />}
                </>
              )}
              {screenWidth <= 768 && (
                <>
                  <SearchBoxRightMobile
                    checkedSearchType={queryParameter.search}
                    livingCountryIds={convertStringToArray(queryParameter.countryList)}
                    livingPlaceIds={convertStringToArray(queryParameter.currentPrefectureList)}
                    bornPlaceIds={convertStringToArray(queryParameter.bornPrefectureList)}
                    paramSearchBox={paramSearchBox}
                    activedTab={queryParameter?.sortColumn ?? 'priority'}
                    queryKeyword={queryParameter?.keyword ?? null}
                    checkedIds={convertStringToArrayNumber(queryParameter.tags)}
                    showLoading={showLoading}
                    setShowLoading={setShowLoading}
                    onSearchLink={onSearchLink}
                    onSearchParamChange={handleSearchParamChange}
                    onClickSearchBoxRight={onClickSearchBoxRight}
                    castData={castData}
                    handleChangePage={handleChangePage}
                    dataUser={dataUser}
                    currentPage={currentPage}
                    handleChangeTab={handleChangeTab}
                    handleChangeSearchArea={handleChangeSearchArea}
                    handleChangeSearchBox={handleChangeSearchBox}
                    totalElements={castData?.totalElements}
                    useSearchValue={useSearchValue}
                    handleChangeSearchLeft={handleChangeSearchLeft}
                    handleClickSearchLeft={handleClickSearchLeft}
                    alliance={alliance}
                    genreTags={genreTags}
                    genreTagsBySubDomain={genreTagsBySubDomain}
                  />
                </>
              )}
            </div>
          </div>
          <div
            className={`${style['area-footer-publish__gototop']} ${!isScrolled ? style['hidden'] : ''}`}
            onClick={scrollToTopSmooth}
          ></div>
        </div>
      </LayoutHome>
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ params, req, res }) => {
  let userData = await clientResource.getUserById({ profileId: params?.profileId, req: req })
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''
  const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`
  const host = req.headers['host'] ?? ''

  let alliance = await allianceRecource.getAlliance(authCookie, subdomain)
  let genreTagsObj = await homeResource.getGenreTags(authCookie, subdomain)
  let tagsBySubDomainObj = await homeResource.getGenreTagsBySubDomain(authCookie, subdomain)
  let allianceInfo = alliance?.data ?? null
  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let isLoginAllianceObj = await allianceRecource.isAllianceLogin(authCookie, subdomain)
  let castCountObj = await adminResource.getCastCount(xsrfToken)

  let isLogin = isLoginObj?.data ?? false
  let isAllianceLogin = isLoginAllianceObj?.data ?? false
  let clientInfo = await clientResource.getClientInfo(authCookie, subdomain)
  let client = clientInfo?.data ?? null
  let castCount = castCountObj.data ?? 0
  let genreTags = genreTagsObj?.data ?? null
  let genreTagsBySubDomain = tagsBySubDomainObj?.data ?? null

  if (!isLogin && !isAllianceLogin) {
    const reqUrl = '/client/top'
    const cookieStrings = serialize('redirect-url', reqUrl, {
      path: '/',
      httpOnly: false,
      expires: new Date(Date.now() + 300000),
    })
    res.setHeader('Set-Cookie', cookieStrings)
  }

  let checkLoginAlliance = false
  if (client != null && allianceInfo != null) checkLoginAlliance = true

  return {
    props: {
      dataUser: typeof userData?.data === 'object' ? userData?.data : null,
      isLogin,
      isAllianceLogin,
      client,
      castCount,
      subdomain,
      alliance: typeof allianceInfo === 'object' ? allianceInfo : null,
      genreTags,
      genreTagsBySubDomain,
      authCookie,
      host,
      xsrfToken,
      sessionToken,
      checkLoginAlliance,
    },
  }
}

export default SearchPage
