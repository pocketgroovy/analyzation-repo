import { Job } from "~/constants/dataFieldJob";

const TableJob1 = ({ job, refinedSubscribers, style }: { job: Job; refinedSubscribers: any[]; style: any }) => {
  const isOfferStatusCondition = () => {
    let flag = false;
    for (let i = 0; i < refinedSubscribers.length; i++) {
      if (refinedSubscribers[i].subscriberStatusText != null) {
        flag = true;
        break;
      }
    }
    return flag;
  };
  const approvalNotes = job?.approvalNotes?.replace(/\n/g, '<br/>');
  return (
    <>
      {(job.approvalStatus == 3 || job.approvalStatus == 4) && job.jobType == 0 && (
        <div className={style['recruit-offer-box']}>
          {job.approvalStatus == 3 && <h2 className={style['recruit-offer-box__h']}>否認理由</h2>}
          {job.approvalStatus == 4 && <h2 className={style['recruit-offer-box__h']}>取り下げ理由</h2>}
          <ul className={style['recruit-offer-box__list']}>
            <li className={style['recruit-offer-box__list__item']}>
              <div className={style['recruit-offer-box__td']}>
                <p
                  className={style['recruit-offer-box__text3']}
                  dangerouslySetInnerHTML={{ __html: approvalNotes || '' }}
                />
              </div>
            </li>
          </ul>
        </div>
      )}

      {job.jobType === 1 && isOfferStatusCondition() && (
        <div className={style['recruit-offer-box']}>
          <h2 className={style['recruit-offer-box__h']}>取り下げ理由</h2>
          <ul className={style['recruit-offer-box__list']}>
            {refinedSubscribers.map((item, index: number) => {
              const subscriberStatusText = item.subscriberStatusText?.replace(/\n/g, '<br/>');
              return (
                <>
                  {item.subscriberStatusText && (
                    <li key={index} className={style['recruit-offer-box__list__item']}>
                      <div className={style['recruit-offer-box__td']}>
                        <p>
                          <a href={`/profile/${item.profileCode}`} rel="noreferrer" target="_blank">■{item.nickname}さん</a>
                        </p>
                        <p
                          className={style['recruit-offer-box__text3']}
                          dangerouslySetInnerHTML={{ __html: subscriberStatusText || '' }}
                        />
                      </div>
                    </li>
                  )}
                </>
              );
            })}
          </ul>
        </div>
      )}
    </>
  );
};

export default TableJob1;
