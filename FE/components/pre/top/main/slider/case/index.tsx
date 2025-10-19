import Image from "next/image";
import React, {useState} from "react";
import Slider from "react-slick";
import maincss from '../../main.module.css';

const CaseSlider = () =>  {

  const [slideIndex, setSlideIndex] = useState(0);

  function Dots() {
    return (
      <div
        className={maincss['logouttop-slide-dots']}
      />
    );
  }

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
          bottom: "-85px",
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
    {id: 0, title: "撮影 / 収録", img: '/images/logouttop/case-photographing.svg'},
    {id: 1, title: "SNS投稿", img: '/images/logouttop/case-sns.svg'},
    {id: 2, title: "CM契約", img: '/images/logouttop/case-cm.svg'},
    {id: 3, title: "ライティング", img: '/images/logouttop/case-writing.svg'},
    {id: 4, title: "イベント出演/登壇", img: '/images/logouttop/case-event.svg'},
    {id: 5, title: "楽曲制作", img: '/images/logouttop/case-music.svg'},
    {id: 6, title: "オーディション", img: '/images/logouttop/case-audition.svg'},
    {id: 7, title: "その他", img: '/images/logouttop/case-other.svg'},
  ]

    return (
      <div className={maincss['logouttop-case__green']}>
        <p className={maincss['logouttop-case__h2']}>現在公開中のオファー</p>
        <Slider {...settings} className={[maincss['logouttop-case__category'], maincss['logouttop-slider']].join(' ')}>
            {items && items.map((item: any, index: any) => {
              return (
                <div key={index} className={[maincss['logouttop-case__category__list'], slideIndex == item.id ? maincss['logouttop-slide-current'] : null ].join(' ')}>
                  <Image src={item.img} alt="" width="148" height="90"/>
                  <p className={maincss['logouttop-case__category__h']}>{item.title}</p>
                  <p className={maincss['logouttop-case__category__text']}>adminで設定する事例紹介。オファータイトルがここに出ます。リンクなし。縦幅はテキスト量により可変。最大文字数100文字</p>
                </div>
              )
            })}
        </Slider>
      </div>
    );
  }

  export default CaseSlider;