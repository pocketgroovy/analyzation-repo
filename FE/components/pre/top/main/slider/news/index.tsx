import React, {useState} from "react";
import Slider from "react-slick";
import maincss from '../../main.module.css';
import Image
 from "next/image";
const NewsSlider = () =>  {

  const [slideIndex, setSlideIndex] = useState(0);

  function PrevArrow(props: any) {
    const { onClick } = props;
    return (
      <div
        className={maincss['logouttop-slide-prev']}
        onClick={onClick}
      />
    );
  }

  function NextArrow(props: any) {
    const { onClick } = props;
    return (
      <div
        className={maincss['logouttop-slide-next']}
        onClick={onClick}
      />
    );
  }

  const settings = {
    autoplay: false,
    dots: true,
    variableWidth: true,
    centerMode: true,
    centerPadding: '0px',
    slidesToShow: 3,
    arrows: true,
    appendDots: (dots: any) => (
      <div
        style={{
          bottom: "-35px",
        }}
      >
        <ul className={maincss['logouttop-slide-dots']}> {dots} </ul>
      </div>
    ),
    customPaging: (i:any) => (
      <div
        style={{
          color: slideIndex == i ? "#ffc000" : "#002",
        }}
      >
        {'●'}
      </div>
    ),
    prevArrow: <PrevArrow />,
    nextArrow: <NextArrow />,
    speed: 200,
    responsive: [
    {
      breakpoint: 769,
      settings: {
        slidesToShow: 1
      },
    },
    ],
    afterChange: (next: any) => setSlideIndex(next)
};

  const items = [
    {
      id: 0, 
      title: "投稿物をチェックする（SNS投稿の確認）",
      text: "ステマ投稿の対策や広告表現チェックなどにご活用いただけます。",
      img: "/images/logouttop/news-offer-report@3x.png",
      width: 152,
      height: 142,
      url: "https://guide.cloudcasting.jp/howtouse/offer_correspondence/offer_report/"
    },
    {
      id: 1, 
      title: "ステルスマーケティング防止の対策について",
      text: "令和5年10月1日よりステルスマーケティングは景品表示法違反となりました。",
      img: "/images/logouttop/news-stealth-marketing-client@3x.png",
      width: 170,
      height: 137,
      url: "https://guide.cloudcasting.jp/stealth_marketing_client/"
    },
    {
      id: 2, 
      title: "キャストプロフィールリニューアル",
      text: "SNSの「平均いいね数」や「平均コメント数」などの数値も確認できるようになりました！",
      img: "/images/logouttop/news-cast-profile@3x.webp",
      width: 136,
      height: 137,
      url: "https://guide.cloudcasting.jp/howtouse/profile/cast-profile/"
    },
    {
      id: 3, 
      title: "増額支払サービス変更",
      text: "交通費・食材代・衣装代・ヘアメイクなど、報酬とは別に「実費増額」が選択できるようになりました！",
      img: "/images/logouttop/news-increase-actual-costs@3x.png",
      width: 164,
      height: 137,
      url: "https://guide.cloudcasting.jp/information/increase-actual-costs/"
    }
  ]

    return (
        <Slider {...settings} className={[maincss['logouttop-case__contents'], maincss.sp, maincss['logouttop-slider']].join(' ')}>
            {items && items.map((item: any, index: any) => {
              return (
                <div key={index} className={[maincss['logouttop-case__contents__list'], slideIndex == item.id ? maincss['logouttop-slide-current'] : null ].join(' ')}>
                  		<div className={maincss['logouttop-news__content__element']}>
                  			<div className={maincss['logouttop-news__content__element-head']}>
                  				<Image src={item.img} alt="" width={item.width} height={item.height} />
                  			</div>
                  			<p style={{fontWeight: 'bold', marginTop: '10px'}}>{item.title}</p>
                  			<p>{item.text}</p>
                  			<p className={maincss['logouttop-news__content__element-url']} style={{textAlign: 'right'}}>
                              <a href={item.url} target={'_blank'}>詳しくはこちら</a>
                  			</p>
                  		</div>
                </div>
              )
            })}
        </Slider>
    );
  }

  export default NewsSlider;