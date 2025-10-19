import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'

import useMessageDetail from 'hooks/useMesageDetail'
import { GetServerSideProps } from 'next'
import { formatAuthToken } from 'utils/formats'
import ReportPage from '~/cast-message/cast-report/report'
import SideBar from '~/cast-message/sidebar'
import CastLayout from '~/layouts/cast-layout/cast-layout'
import HeadMessage from '~/message-detail/head-message/head-message'
import style from '../../../../style.module.css'
import snsPostResource from 'services/snsPostResource'

const PostJob = ({ xsrfToken, sessionToken, host }: any) => {
  const { getListMessage, messageDetailData, fetchDetailJob } = useMessageDetail()
  const [listPost, setListPost] = useState()

  const router = useRouter()
  const id = router?.query?.offerId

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

  useEffect(() => {
    if (id) {
      fetchDataDetail()
    }
  }, [router])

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
          <ReportPage jobType={'offer'} detailData={messageDetailData} />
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
export default PostJob
