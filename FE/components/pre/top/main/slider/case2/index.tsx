import React, {useState} from "react";
import Slider from "react-slick";
import maincss from '../../main.module.css';
import Image
 from "next/image";
const Case2Slider = () =>  {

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
      title: "SNSプロモーション", 
      text: "Z世代・学生・新社会人から人気の高い平成フラミンゴさんなどをキャスティング！TikTokでの製品紹介動画を投稿！",
      img: '/images/logouttop/case-01.jpg'
    },
    {
      id: 1, 
      title: "イメージ契約", 
      text: "ふるさと納税・返礼品のイメージキャラクターに井戸田潤さんなど、複数のタレントやインフルエンサーをキャスティング！",
      img: '/images/logouttop/case-02.jpg'
    },
    {
      id: 2, 
      title: "オウンドメディア", 
      text: "プロモーションターゲットに近いタレントやインフルエンサーを多数キャスティング！マガジンコンテンツを制作＆更新！",
      img: '/images/logouttop/case-03.jpg'
    },
    {
      id: 3, 
      title: "YouTubeタイアップ", 
      text: "“バズレシピ”でおなじみの料理研究家リュウジさんをキャスティングし、販売商品を使ったレシピをYouTubeで紹介！",
      img: '/images/logouttop/case-04.jpg'
    },
    {
      id: 4, 
      title: "イベント出演", 
      text: "横浜DeNAベイスターズの試合の始球式に手越祐也さんをキャスティング！WEB企画とPRでメディアにも多数掲載！",
      img: '/images/logouttop/case-05.jpg'
    },
    {
      id: 5, 
      title: "イベント出演", 
      text: "大ブレイク中の人気お笑いコンビ「ミルクボーイ」をキャスティング！施設利用のお客さま限定のイベントを実施！",
      img: '/images/logouttop/case-06.jpg'
    },
  ]

    return (
        <Slider {...settings} className={[maincss['logouttop-case__contents'], maincss.sp, maincss['logouttop-slider']].join(' ')}>
            {items && items.map((item: any, index: any) => {
              return (
                <div key={index} className={[maincss['logouttop-case__contents__list'], slideIndex == item.id ? maincss['logouttop-slide-current'] : null ].join(' ')}>
                  <div className={maincss['logouttop-case__contents__pic']}><Image src={item.img} alt="" width="372" height="224" /></div>
      						<p className={maincss['logouttop-case__contents__h']}>{item.title}</p>
						      <p className={maincss['logouttop-case__contents__text']}>{item.text}</p>
                </div>
              )
            })}
        </Slider>
    );
  }

  export default Case2Slider;