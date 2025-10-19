import React from 'react'
import CastPost from '~/cast-message/cast-post'
import Report from '~/cast-message/cast-report'
import StepReport from '~/cast-message/step-report'

const CastReport = ({ jobType, detailData, listPost, listReport }: any) => {
  return (
    <div style={{ backgroundColor: '#f7f7fb', width: '100%' }}>
      {detailData?.detailJob?.messages?.obj?.job?.snsCheckOptionBeforePosting == 1 && (
        <>
          <StepReport />
          <CastPost jobType={jobType} detailData={detailData} listPost={listPost} />
        </>
      )}
      <Report jobType={jobType} detailData={detailData} listReport={listReport} />
      <div className="footer-gray message-footer">© BIJIN&Co.</div>
    </div>
  )
}

export default CastReport
