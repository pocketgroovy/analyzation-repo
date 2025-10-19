import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'

import useMessageDetail from 'hooks/useMesageDetail'
import { GetServerSideProps } from 'next'
import { formatAuthToken } from 'utils/formats'
import InsightReport from '~/cast-message/cast-report/insight'
import SideBar from '~/cast-message/sidebar'
import CastLayout from '~/layouts/cast-layout/cast-layout'
import HeadMessage from '~/message-detail/head-message/head-message'
import style from '../../../../../style.module.css'
import snsPostResource from 'services/snsPostResource'

const InsightReportPage = ({ xsrfToken, sessionToken, host }: any) => {
  const { getListMessage, messageDetailData, fetchDetailJob } = useMessageDetail()
  const [detailReport, setDetailReport] = useState()
  const [listPost, setListPost] = useState()

  const router = useRouter()
  const id = router?.query?.offerId
  const snsPostReportId = router?.query?.id

  const fetchDataDetail = async () => {
    fetchDetailJob(
      { id, cookie: formatAuthToken(sessionToken, xsrfToken), xsrfToken, host, callJob: false },
      () => {},
      () => {
        router.push('/cast/login-form');
      }
    )

    const resultList = await snsPostResource.getListPostDraft(
      messageDetailData?.detailJob.messages?.obj.jobId,
      messageDetailData?.detailJob.auth?.obj.userId
    )
    if (resultList?.status == 200) {
      setListPost(resultList?.data.data)
    }
  }

  const fetchDetailReport = async () => {
    const result = await snsPostResource.getDetailReport(
      snsPostReportId,
      messageDetailData?.detailJob.messages?.obj.jobId,
      messageDetailData?.detailJob.auth?.obj.userId
    )
    if (result?.status == 200) {
      setDetailReport(result?.data.data)
    }
  }

  useEffect(() => {
    if (id && !Object.keys(messageDetailData.detailJob).length) {
      fetchDataDetail()
    }
  }, [router])

  useEffect(() => {
    if (Object.keys(messageDetailData.detailJob).length) {
      fetchDetailReport()
    }
  }, [messageDetailData.detailJob])

  return (
    <CastLayout
      isTopReduce={messageDetailData?.detailJob.auth?.obj.agencyCode !== 'GHHm'}
      auth={messageDetailData?.detailJob.auth?.obj}
      displayFooter={false}
    >
      <div style={{ marginTop: 54 }} className={style['mt0']}>
        <div className={style['sp']}>
          <HeadMessage />
        </div>
        <div className={style['container']}>
          <InsightReport jobType={'offer'} detailData={messageDetailData} detailReport={detailReport} />
          <SideBar messageDetailData={messageDetailData} active={4} link={'offer'} listPost={listPost}/>
        </div>
      </div>
    </CastLayout>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = context.req.cookies['SESSION'] ?? ''
  const host = context.req.headers['host'] ?? ''

  return {
    props: {
      xsrfToken,
      sessionToken,
      host,
    },
  }
}
export default InsightReportPage
