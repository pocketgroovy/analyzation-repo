import useMessageDetail from 'hooks/useMesageDetail'
import { GetServerSideProps } from 'next'
import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'
import snsPostResource from 'services/snsPostResource'

import { formatAuthToken } from 'utils/formats'
import SideBar from '~/cast-message/sidebar'
import CastReport from '~/cast-report'
import CastLayout from '~/layouts/cast-layout/cast-layout'
import HeadMessage from '~/message-detail/head-message/head-message'
import style from '../../style.module.css'

const PostJob = ({ xsrfToken, sessionToken, host }: any) => {
  const { getListMessage, messageDetailData, fetchDetailJob } = useMessageDetail()
  const [listPost, setListPost] = useState()
  const [listReport, setListReport] = useState()

  const router = useRouter()
  const id = router?.query?.id

  const fetchDataDetail = async () => {
    await fetchDetailJob(
      { id, cookie: formatAuthToken(sessionToken, xsrfToken), xsrfToken, host, callJob: true },
      () => {},
      () => {
        router.push('/cast/login-form');
      }
    )
  }

  const fetchListPostDraft = async () => {
    const result = await snsPostResource.getListPostDraft(
      messageDetailData?.detailJob.messages?.obj.jobId,
      messageDetailData?.detailJob.auth?.obj.userId
    )
    if (result?.status == 200) {
      setListPost(result?.data.data)
    }
  }

  const fetchListReport = async () => {
    const result = await snsPostResource.getListReport(
      messageDetailData?.detailJob.messages?.obj.jobId,
      messageDetailData?.detailJob.auth?.obj.userId
    )
    if (result?.status == 200) {
      setListReport(result?.data.data)
    }
  }

  useEffect(() => {
    if (id && !Object.keys(messageDetailData.detailJob).length) {
      fetchDataDetail()
    }
  }, [router, id])

  useEffect(() => {
    if (Object.keys(messageDetailData.detailJob).length) {
      fetchListPostDraft()
      fetchListReport()
    }
  }, [messageDetailData.detailJob])

  return (
    <CastLayout
      isTopReduce={messageDetailData?.detailJob.auth?.obj.agencyCode !== 'GHHm'}
      auth={messageDetailData?.detailJob.auth?.obj}
      displayFooter={false}
    >
      <div style={{ marginTop: 54 }}>
        <HeadMessage />
        <div className={style['container']}>
          <CastReport jobType={'job'} detailData={messageDetailData} listPost={listPost} listReport={listReport} />
          <SideBar messageDetailData={messageDetailData} active={4} link={'job'} listPost={listPost} />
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
export default PostJob
