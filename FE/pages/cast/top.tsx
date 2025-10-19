import { GetServerSideProps, NextPage } from 'next'

import React, { createRef, useCallback, useEffect, useState } from 'react'
import { Router, useRouter } from 'next/router'

import TopAlert from '../../components/cast-top/top-alert/top-alert'
import TopSearch from '../../components/cast-top/top-search/top-search'
import TopSkill from '../../components/cast-top/top-skill/top-skill'
import TopSlide from '../../components/cast-top/top-slide/top-slide'
import CastLayout from '../../components/layouts/cast-layout/cast-layout'
import castTopApi from '../../services/cast-top'
import offerTypeApi from '../../services/offerTypeResource'
import OfferList from '../../components/cast-top/offer-list/offer-list'
import Button from '../../components/common/Button/Button'
import PopupNotification from '~/cast-top/popup/popup-notification/popup-notification'
import Banner from '../../components/cast-top/banner/banner'
import EditProfile from '../../components/cast-top/edit-profile/edit-profile'
import PublishProfile from '../../components/cast-top/publish-profile/publish-profile'
import News from '../../components/cast-top/news/news'
import ModalOffers from '../../components/cast-top/popup/modal-offers/modal-offers'
import Recommend from '../../components/cast-top/popup/recommend/recommend'
import { formatDate } from '../../utils/formats'
import NoOffer from '../../components/cast-top/no-offer/no-offer'
import EpJobModal from '../../components/cast-top/popup/ep-job-modal/ep-job-modal'
import JobAlertsModal from '../../components/cast-top/popup/job-alerts/job-alert-modal'
import modelResourceApi from '../../services/modelResource'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSearch } from '@fortawesome/free-solid-svg-icons';
import styles from './style.module.css';

const Top: NextPage = ({ data, offerType, dataCountAdmin, auth, notificationPopup }: any) => {
  console.log('data', data)
  const router = useRouter()
  const [modal, setModal] = useState<any>([])
  const [rootModal, setRootModal] = useState<any>([])
  const [currentModal, setCurrentModal] = useState<any>({})
  const [jobValid, setJobValid] = useState<any>()
  const [jobAlert, setjobAlert] = useState<any>([])
  const [offerData, setOfferData] = useState<any>([])
  const [epJobData, setEpJobData] = useState<any>([])
  const [jobRecData, setJobRecData] = useState<any>([])

  const isTopReduce = data?.self?.isOpenProfile === 0 && data?.self?.agencyCode === 'GHHm'
  const isMoreSideBar = data?.self?.agencyCode !== 'GHHm'

  const handleCloseModal = () => {
    let newModal = [...modal]
    if (newModal?.length > 0) {
      let current = newModal.shift()
      if (current?.type === 'offers') {
        const jobArray = offerData ? [...offerData] : []
        const currentJob = jobArray.shift()
        current = { ...current, data: currentJob }
      } else if (current?.type === 'jobAlerts') {
        const jobArray = jobAlert ? [...jobAlert] : []
        const currentJob = jobArray.shift()
        current = { ...current, data: currentJob, show: true }
        setjobAlert(jobArray)
      } else if (current?.type === 'newEpJob') {
        const jobArray = epJobData ? [...epJobData] : []
        const currentJob = jobArray.shift()
        current = { ...current, data: currentJob }
        setEpJobData(jobArray)
      } else if (current?.type === 'recommend') {
        const jobArray = jobRecData ? [...jobRecData] : []
        const currentJob = jobArray.shift()
        current = { ...current, data: currentJob, show: true }
        setJobRecData(jobArray)
      }
      setModal(newModal)
      setCurrentModal(current)
    } else {
      setCurrentModal({})
    }
  }

  const handleCloseNotificationModal = async (checkedValue: any) => {
    if (checkedValue == true) {
      localStorage.setItem('notification+' + 'userId=' + auth?.profileCode + '+popupId=' + notificationPopup?.id, 'off')
      if (notificationPopup) {
        localStorage.setItem('version' + '+popupId=' + notificationPopup?.id, notificationPopup?.version)
      }
    }
    if (checkedValue == false) {
      localStorage.removeItem('notification+' + 'userId=' + auth?.profileCode + '+popupId=' + notificationPopup?.id)
    }
    handleCloseModal()
  }

  const filterExpireJob = (jobs: any) => {
    return jobs?.filter((job: any) => {
      if (window.localStorage !== undefined) {
        const currentYear = new Date().getFullYear()
        const jobYear = formatDate(job?.workStartDatetime, 'YYYY')
        const isExpired =
          jobYear?.toString() === currentYear?.toString() && localStorage.getItem(job?.jobToken) !== 'off'
        return isExpired
      }
    })
  }

  const handleOpenModal = useCallback(
    (modalData: any[], jobsAlertsData: any, newEpJobsData: any, offerJobData: any, jobRecommendData: any) => {
      setOfferData(offerJobData)
      setjobAlert(jobsAlertsData)
      setEpJobData(newEpJobsData)
      setJobRecData(jobRecommendData)
      const newModalData = [...modalData].map((item: any, index: number) => ({ ...item, index }))
      setRootModal([...newModalData])
      if (newModalData?.length > 0) {
        let current = newModalData?.shift()
        if (current?.type === 'notification') {
          current = { ...current, show: true }
        }
        if (current?.type === 'offers') {
          const data = offerJobData?.shift()
          current = { ...current, data: data, show: true }
        }
        if (current?.type === 'jobAlerts') {
          const data = jobsAlertsData?.shift()
          current = { ...current, data: data, show: true }
        }
        if (current?.type === 'newEpJob') {
          const data = newEpJobsData?.shift()
          current = { ...current, data: data, show: true }
        }
        if (current?.type === 'recommend') {
          current = { ...current, data: jobRecommendData?.shift(), show: true }
        }
        setModal(newModalData)
        setCurrentModal(current)
      }
    },
    [jobAlert]
  )

  useEffect(() => {
    let arrayModal: any = []
    let jobsAlertsData: any = []
    let newEpJobsData: any = []
    let offerJobData: any = []
    let jobExpire: any = []
    if (window.localStorage !== undefined) {
      const notificationStorageKey =
        'notification+' + 'userId=' + auth?.profileCode + '+popupId=' + notificationPopup?.id
      const versionStorageKey = 'version' + '+popupId=' + notificationPopup?.id
      var keysToRemove = []
      for (var i = 0; i < localStorage.length; i++) {
        var key = localStorage.key(i)
        if (key?.startsWith('notification') && key != notificationStorageKey) {
          if (key != null) keysToRemove.push(key)
        }
        if (key?.startsWith('version') && key != versionStorageKey) {
          if (key != null) keysToRemove.push(key)
        }
      }
      for (var j = 0; j < keysToRemove.length; j++) {
        localStorage.removeItem(keysToRemove[j])
      }

      const checkShowPopup =
        localStorage.getItem(notificationStorageKey) !== 'off' || localStorage.getItem(notificationStorageKey) === null
      let versionStorage = localStorage.getItem(versionStorageKey)
      let numberVersion = 1
      if (versionStorage != null && versionStorage != '1') {
        numberVersion = parseInt(versionStorage)
      }
      let checkVersion = false
      if (notificationPopup) {
        checkVersion = numberVersion < notificationPopup?.version
      }
      let showNotificationModal = false
      if (notificationPopup) {
        showNotificationModal = checkShowPopup || checkVersion
      }
      if (isTopReduce) {
        arrayModal = [
          showNotificationModal && { type: 'notification', show: false },
          data?.offers?.obj?.length > 0 ? { type: 'offers', show: false } : null,
          data?.jobAlerts?.obj?.length > 0 ? { type: 'jobAlerts', show: false } : null,
          data?.newEpJobs?.obj?.length > 0 ? { type: 'newEpJob', show: false } : null,
        ].filter((v: any) => v)
      } else {
        jobExpire = filterExpireJob([...(data?.newEpJobs?.obj || [])])
        newEpJobsData = [...(data?.newEpJobs?.obj || [])].filter((item) => !jobExpire.includes(item))
        offerJobData = [...(data?.offers?.obj || [])].filter((item) => item?.status === 6)

        setJobValid(jobExpire)
        setEpJobData(newEpJobsData)

        const jobRecommend = Array(jobExpire?.length)
          .fill({ type: 'recommend', show: false })
          ?.map((item: any) => ({ ...item, ref: createRef() }))

        const jobAlerts = Array(data?.jobAlerts?.obj?.length)
          .fill({ type: 'jobAlerts', show: false })
          ?.map((item: any) => ({ ...item, ref: createRef() }))

        setjobAlert(data?.jobAlerts?.obj)
        const newData = { ...data }

        jobsAlertsData = [...newData?.jobAlerts?.obj]

        arrayModal = [
          showNotificationModal ? { type: 'notification', show: false } : null,
          offerJobData?.length > 0 ? { type: 'offers', show: false } : null,
          jobAlerts.length > 0 ? jobAlerts : null,
          newEpJobsData?.length > 0 ? { type: 'newEpJob', show: false } : null,
          jobExpire?.length > 0 ? jobRecommend : null,
        ]
          .filter((v: any) => v)
          .reduce((curr: any, prev: any) => curr.concat(prev), [])
      }

      handleOpenModal(arrayModal, jobsAlertsData, newEpJobsData, offerJobData, jobExpire)
    }
  }, [])

  useEffect(() => {
    const close = (e: any) => {
      if (e.keyCode === 27) {
        handleCloseModal()
      }
    }
    window.addEventListener('keydown', close)
    return () => window.removeEventListener('keydown', close)
  }, [modal])

  useEffect(() => {
    if (!data) {
      router.push('/cast/login-form')
    }
  }, [router])

  if (!data) {
    return null
  }

  return (
    <>
      <CastLayout
        isTopReduce={isMoreSideBar}
        isDisplayPaymentRecord={dataCountAdmin?.result}
        title="CLOUDCASTING"
        auth={auth}
      >
        {isTopReduce ? (
          <div className="wrap-top" style={{ paddingBottom: '2.5rem' }}>
            <Banner />
            <div className="area-all">
              {data?.offers?.obj?.length > 0 ? (
                <OfferList title={`${data?.nickname}さんへのオファー`} listOfferData={data?.offers?.obj} offerTypeList={offerType}/>
              ) : (
                <NoOffer />
              )}
              {data?.newJobs?.length > 0 && <OfferList title="" listOfferData={data?.newJobs} offerTypeList={offerType}/>}
              <EditProfile />
              <PublishProfile />
              <News notices={data?.notices?.content} />
            </div>
          </div>
        ) : (
          <>
            <TopAlert noticeId={data?.noticeOne?.id} title={data?.noticeOne?.title} />
            <TopSlide slides={data?.jobOne?.obj ? [data.jobOne.obj] : []} />
            <div className="area-all" style={{ maxWidth: '375px', paddingLeft: '0', paddingRight: '0' }}>
              {data?.offers?.obj?.length > 0 && (
                <OfferList title={`${data?.nickname}さんへのオファー`} listOfferData={data?.offers?.obj} offerTypeList={offerType}/>
              )}
            </div>
            <div className={styles.search}>
              <div>
              <span 
              className={styles.titleSearch}
              >＼応募可能なオファーはこちら／</span>
              <Button
                className={styles.searchButton}
                onClick={() => router.push('/cast/job/search?genre=&region=')}
              >
                <div style={{display: "flex", alignItems: "center", justifyContent: "center"}}>
                <FontAwesomeIcon icon={faSearch} style={{fontSize: "12px", alignItems: "center", paddingRight: "3px"}}/>&nbsp;
                <span style={{fontSize: "14px", alignItems: "center"}}>募集オファーを探す</span>
                </div>
              </Button>
              </div>
        </div>
          </>
        )}
      </CastLayout>
      {notificationPopup != null && (
        <PopupNotification
          onClose={handleCloseNotificationModal}
          show={currentModal?.type === 'notification'}
          data={notificationPopup}
        />
      )}
      <ModalOffers
        onClose={handleCloseModal}
        show={currentModal?.type === 'offers' && currentModal?.data?.status === 6}
        userName={data?.nickname}
        offer={currentModal?.data}
      />
      {rootModal?.map((item: any, index: any) => {
        return (
          item.type === 'jobAlerts' && (
            <JobAlertsModal
              key={index}
              onClose={handleCloseModal}
              show={currentModal?.index === item.index}
              job={currentModal?.data}
              offerTypeValue={offerType}
            />
          )
        )
      })}
      <EpJobModal
        onClose={handleCloseModal}
        show={currentModal?.type === 'newEpJob'}
        job={currentModal?.data}
        offerTypeValue={offerType}
      />
      {rootModal?.map((item: any, index: any) => {
        return (
          item.type === 'recommend' && (
            <Recommend
              key={index}
              onClose={handleCloseModal}
              show={currentModal?.index === item.index}
              data={currentModal?.data}
            />
          )
        )
      })}
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = context.req.cookies['SESSION'] ?? ''
  const subdomain = context.req.headers['host'] ?? ''

  const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`

  const res = await castTopApi.fetchDataPage({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  const offerType = await offerTypeApi.fetchDataCast({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  const dataCountAdmin = await modelResourceApi.fetchCountAdminPaymentRecord({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  const notificationPopup = await castTopApi.getPublicPopup({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  let auth = res?.data?.auth?.obj
  if (!auth) {
    auth = await modelResourceApi.fetchAuth({
      'X-XSRF-TOKEN': xsrfToken,
      Cookie: authCookie,
      host: subdomain,
      'X-HOST': subdomain,
    })
  }
  auth = typeof auth?.data === 'string' ? {} : auth

  return {
    props: {
      data: typeof res?.data === 'object' ? res?.data : null,
      offerType: typeof offerType?.data === 'object' ? offerType?.data : null,
      dataCountAdmin: typeof dataCountAdmin?.data === 'object' ? dataCountAdmin?.data : null,
      auth: auth,
      notificationPopup: typeof notificationPopup?.data === 'object' ? notificationPopup?.data : null,
    },
  }
}
export default Top
