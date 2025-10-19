/* eslint-disable @next/next/no-sync-scripts */
import { GetServerSideProps, NextPage } from 'next'
import { useEffect, useState } from 'react'
import { useRouter } from 'next/router'
import clientResource from 'services/clientResource'
import CastManager from '~/client/job/CastManager'
import CastRecommend from '~/client/job/CastRecommend'
import OfferDetail from '~/client/job/OfferDetail'
import TabHeader from '~/client/job/TabHeader'
import TabJob from '~/client/job/TabJob'
import CastFooter from '~/pre/common/cast-footer'
import PostHeader from '~/pre/common/post-header'
import SideBar from '~/pre/common/sidebar'
import style from './style.module.css'
import RejectDetailModal from '~/client/job/Modal/RejectDetailModal'
import _ from 'lodash'
import allianceRecource from 'services/allianceResource'
import HeaderLoginAlliance from '~/ProfilePage/Header/headerLoginAlliance'
import FooterAlliance from '~/ProfilePage/Footer/alliance'
import PostFooter from '~/ProfilePage/Footer/alliance/PostFooter'
import Head from 'next/head'
import { serialize } from 'cookie'

const JobDetail: NextPage = ({ data, client, alliance, offerTypeList, paymentValue }: any) => {
  const router = useRouter()
  const [tab, setTab] = useState(1)
  const [tabHeader, setTabHeader] = useState(1)
  const [active, setActive] = useState(1)
  const [openRejectModal, setOpenRejectModal] = useState<{ id: number; open: boolean }[]>([])
  const [offerRejectList, setOfferRejectList] = useState<any[]>([])

  const handleOpenRejectModal = () => {
    let resultArr: any = []
    data?.castList.forEach((cast: any) => {
      if (
        cast?.offerReject != null &&
        (cast?.subscriberStatus == 2 || cast?.subscriberStatus == 3 || cast?.subscriberStatus == 4) &&
        cast?.offerReject?.clientNotificationFlg == 1
      ) {
        resultArr.push(cast)
        resultArr.sort(function (a: any, b: any) {
          if (a.offerReject.created < b.offerReject.created) return 1
          if (a.offerReject.created > b.offerReject.created) return -1
          return 0
        })
      }
    })
    setOfferRejectList(resultArr)
    if (resultArr != null && resultArr.length > 0) {
      const _openRejectModal = resultArr.map((_: any, index: number) => ({ id: index, open: true }))
      setOpenRejectModal(_openRejectModal)
    }
  }

  const handleCloseModal = (id: number) => {
    const _openModal = [...openRejectModal]
    _openModal[id].open = false
    setOpenRejectModal(_openModal)
  }

  useEffect(() => {
    handleOpenRejectModal()
  }, [])

  useEffect(() => {
    const tabStogare = JSON.parse(sessionStorage.getItem('displayDetailMode' + data?.job?.id) || '1')
    console.log('tabStogare',tabStogare)
    setTab(tabStogare)
    setActive(tabStogare)
  }, [tab, active])

  useEffect(() => {
    if (!data) {
      router.push('/client/login-form')
    }
  }, [router])
  if (!data) {
    return null
  }

  const convertData = (_dataShow: any) => {
    const dataShow = _.cloneDeep(_dataShow)
    if (data.job.workPrefectureId) {
      var prefTempInit = true
      var workPrefectureIdArr = data.job.workPrefectureId.split(',')
      for (var i = 1; i <= 47; i++) {
        dataShow['workPrefectureId' + i] = parseInt(workPrefectureIdArr[i - 1]) ? true : false
        if (prefTempInit) {
          prefTempInit = dataShow['workPrefectureId' + i]
        }
      }
      dataShow['workPrefectureId0'] = prefTempInit
    }
    if (data.job.imageUsageNoLimit) {
      dataShow.imageUsageNoLimit = data.job.imageUsageNoLimit
    }
    if (data.job.acceptsSuggestions) {
      dataShow.acceptsSuggestions = 1
    }
    if (!data.job.acceptsSuggestions) {
      dataShow.acceptsSuggestions = 0
    }
    if (data.job?.clientPreparation) {
      let clientPreparationArr = data.job.clientPreparation.split(',')
      let textArray = []
      let etc = 0
      for (let i = 0; i < clientPreparationArr.length; i++) {
        let tmp = parseInt(clientPreparationArr[i]) == 1 ? true : false
        if (tmp) {
          let text = ''
          if (i == 0) {
            text = 'その他'
            etc = 1
          } else if (i == 1) {
            text = 'なし'
          } else if (i == 2) {
            text = '衣装'
          } else if (i == 3) {
            text = 'ヘアメイク'
          } else if (i == 4) {
            text = '昼食'
          } else if (i == 5) {
            text = '宿泊施設'
          } else if (i == 6) {
            text = '機材'
          } else if (i == 7) {
            text = 'PA エンジニア'
          } else if (i == 8) {
            text = 'マイク'
          }
          textArray.push(text)
        }
      }
      dataShow.clientPreparation = textArray.join('、')
      dataShow.clientPreparationEtc = etc
    }

    if (data.job.recruitmentAgeMin && data.job.recruitmentAgeMax) {
      dataShow.ageInRangeText = data.job.recruitmentAgeMin + '歳 ～ ' + data.job.recruitmentAgeMax + '歳'
    } else if (data.job.recruitmentAgeMin && !data.job.recruitmentAgeMax) {
      dataShow.ageInRangeText = data.job.recruitmentAgeMin + '歳 ～ 上限なし'
    } else if (!data.job.recruitmentAgeMin && data.job.recruitmentAgeMax) {
      dataShow.ageInRangeText = '下限なし ～ ' + data.job.recruitmentAgeMax + '歳'
    } else {
      dataShow.ageInRangeText = '年齢不問'
    }
    return dataShow
  }

  return (
    <>
      <Head>
        <title>
          モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING
        </title>
         {/* @ts-ignore */}
        <script src={`${paymentValue?.apiUrl}?k_TokenNinsyoCode=${paymentValue?.tokenCode}`} callBackFunc='setToken' className="spsvToken"></script>
      </Head>
      {alliance ? (
        <HeaderLoginAlliance alliance={alliance} client={client} />
      ) : (
        <PostHeader data={data} client={client} isShowIconGuide={true} />
      )}
      <SideBar active={active}></SideBar>
      <TabHeader
        data={data}
        onChange={(value: number) => {
          setTabHeader(value)
        }}
      />
      {tabHeader === 1 && (
        <div className={style['container']}>
          <TabJob
            data={data}
            onChange={(value: number) => {
              setTab(value)
              sessionStorage.setItem('displayDetailMode' + data.job.id, JSON.stringify(value))
            }}
          />
          <div style={{ display: tab === 1 ? 'block' : 'none' }}>
            <OfferDetail data={data.job} dataShow={convertData(data.job)} client={data.client} datajob={data} offerTypeList={offerTypeList} />
          </div>
          <div style={{ display: tab === 2 ? 'block' : 'none' }}>
            <CastManager data={data} />
          </div>
          <div style={{ display: tab === 3 ? 'block' : 'none' }}>
            <CastRecommend data={data} />
          </div>
        </div>
      )}
      {alliance ? (
        <div>
          <PostFooter alliance={alliance} />
          <FooterAlliance footer={alliance} />
        </div>
      ) : (
        <CastFooter />
      )}
      {openRejectModal.length > 0 &&
        offerRejectList.map((cast: any, index: number) => (
          <div key={index}>
            <RejectDetailModal
              open={openRejectModal[index]?.open}
              data={cast}
              onClose={() => {
                handleCloseModal(index)
              }}
            />
          </div>
        ))}
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ params, req, res }) => {
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''

  const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
  let jobData = await clientResource.getJobById({ jobId: params?.jobId, req: req })
  let offerTypeList = await clientResource.getOfferTypeList({req: req})
  let paymentValue = await clientResource.getPaymentValue({req: req})
  let clientInfo = await clientResource.getClientInfo(authCookie, subdomain)
  let alliance = await allianceRecource.getAlliance(authCookie, subdomain)
  let allianceInfo = alliance?.data ?? null
  let client = clientInfo?.data ?? null

  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let isLoginAllianceObj = await allianceRecource.isAllianceLogin(authCookie, subdomain)
  let isLogin = isLoginObj?.data ?? false
  let isAllianceLogin = isLoginAllianceObj?.data ?? false

  if (!isLogin && !isAllianceLogin) {
    const reqUrl = req?.url ?? '/client/top'
    const cookieStrings = serialize('redirect-url', reqUrl, {
      path: '/',
      httpOnly: false,
      expires: new Date(Date.now() + 300000),
    })
    res.setHeader('Set-Cookie', cookieStrings)
    return {
      redirect: {
        destination: '/client/login-form',
        permanent: false,
      },
    }
  }

  return {
    props: {
      data: typeof jobData?.data === 'object' ? jobData?.data : null,
      offerTypeList: offerTypeList?.data ?? null,
      paymentValue: paymentValue?.data ?? null,
      client: typeof client === 'object' ? client : null,
      alliance: typeof allianceInfo === 'object' ? allianceInfo : null,
    },
  }
}

export default JobDetail
