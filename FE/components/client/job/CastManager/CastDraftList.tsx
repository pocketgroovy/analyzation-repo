import { useEffect, useState } from 'react'
import snsPostResource from 'services/snsPostResource'
import HeaderDraft from '~/client/common/HeaderDraft'
import CastDraft from './CastDraft'
import CastReportList from './CastReportList'

const CastDraftList = ({ data, subscriber }: any) => {
  const [tab, setTab] = useState(1)
  const [listDetailDraft, setListDetailDraft] = useState()

  const fetchListDetailDraft = async () => {
    const result = await snsPostResource.fetchListDetailDraft(data.job.id, subscriber.userId)
    if (result.status == 200) {
      setListDetailDraft(result.data.data)
    }
  }

  useEffect(() => {
    fetchListDetailDraft()
  }, [data, subscriber])

  useEffect(() => {
    let tabDraftList = sessionStorage.getItem("tabDraftList");
    if(tabDraftList == '2'){
      setTab(2)
    } else {
      setTab(1)
    }
  }, [])

  return (
    <>
      <HeaderDraft
        data={data}
        subscriber={subscriber}
        onChange={(value: number) => {
          setTab(value)
        }}
        active={tab}
      />
      {tab === 1 && <CastDraft listDetailDraft={listDetailDraft} profileCode={subscriber?.profileCode} />}
      {tab === 2 && <CastReportList data={data} subscriber={subscriber} />}
    </>
  )
}

export default CastDraftList
