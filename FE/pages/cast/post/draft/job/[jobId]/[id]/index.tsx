import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'

import useMessageDetail from 'hooks/useMesageDetail'
import { GetServerSideProps } from 'next'
import { formatAuthToken } from 'utils/formats'
import PostEdit from '~/cast-message/cast-post/edit'
import SideBar from '~/cast-message/sidebar'
import CastLayout from '~/layouts/cast-layout/cast-layout'
import HeadMessage from '~/message-detail/head-message/head-message'
import style from '../../../../../style.module.css'
import snsPostResource from 'services/snsPostResource'

const PostEditPage = ({ xsrfToken, sessionToken, host }: any) => {
  const { getListMessage, messageDetailData, fetchDetailJob } = useMessageDetail()
  const [detailPostDraft, setDetailPostDraft] = useState()
const [listPost, setListPost] = useState()

  const router = useRouter()
  const id = router?.query?.jobId
  const snsPostDraftId = router?.query?.id

  const fetchDataDetail = () => {
    fetchDetailJob(
      { id, cookie: formatAuthToken(sessionToken, xsrfToken), xsrfToken, host, callJob: true },
      () => {},
      () => {
        router.push('/cast/login-form');
      }
    )
  }

  const fetchDetailPostDraft = async () => {
    const result = await snsPostResource.getDetailPostDraft(
      snsPostDraftId,
      messageDetailData?.detailJob.messages?.obj.jobId,
      messageDetailData?.detailJob.auth?.obj.userId
    )
    if (result?.status == 200) {
      setDetailPostDraft(result?.data.data)
    }

    const listDraft = await snsPostResource.getListPostDraft(
      messageDetailData?.detailJob.messages?.obj.jobId,
      messageDetailData?.detailJob.auth?.obj.userId
    )
    if (listDraft?.status == 200) {
      setListPost(listDraft?.data.data)
    }
  }

  useEffect(() => {
    if (id && !Object.keys(messageDetailData.detailJob).length) {
      fetchDataDetail()
    }
  }, [router])

  useEffect(() => {
    if (Object.keys(messageDetailData.detailJob).length) {
      fetchDetailPostDraft()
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
          <PostEdit jobType={'job'} detailData={messageDetailData} detailPostDraft={detailPostDraft} />
          <SideBar messageDetailData={messageDetailData} active={4} link={'job'} listPost = {listPost}/>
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
export default PostEditPage
