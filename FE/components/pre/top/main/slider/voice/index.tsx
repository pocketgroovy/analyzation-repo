import Image from "next/image";
import React, {useState}  from "react";
import Slider from "react-slick";
import maincss from '../../main.module.css';

const VoiceSlider = () =>  {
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
          bottom: "-45px",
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
      title: "Instagram PR投稿", 
      comment:"商品についての説明を明確に記載いただいたり、イメージにあった可愛い写真を投稿いただけて満足です。", 
      detail:"赤ちゃん向けの商品を紹介してくれるママインスタグラマーを募集。3日間で数十名の応募があり、4名のインスタグラマーを起用して商品をPRいただきました。",
      img: '/images/logouttop/voice-1.svg'
    },
    {
      id: 1,
      title: "イメージ撮影/男女モデル募集", 
      comment:"最高の笑顔と姿勢でとても素敵な写真を撮ることができました！ありがとうございました。", 
      detail:"地方撮影のモデルを募集。交通費負担や近隣県からの応募を募るなどの工夫で数十名の応募を獲得。メッセージを使った細やかなやり取りでスムーズに撮影が完了しました。",
      img: '/images/logouttop/voice-2.svg'},
    {
      id: 2,
      title: "コンテンツ作成", 
      comment:"作成いただいたコンテンツはYouTubeの内容もきちんと作りこみがされており、見た職員から好評でした。", 
      detail:"特定の職業従事者など、ニッチなターゲット層に商品をPRしてくれるYouTuberへ指名オファー。チャンネルでの紹介はもちろん、サイトコンテンツとしても紹介させていただきました。",
      img: '/images/logouttop/voice-3.svg'},
  ]


    return (
      <Slider {...settings} className={[maincss['logouttop-voice__flex'], maincss.sp, maincss['logouttop-slider']].join(' ')}>
         {items && items.map((item: any, index: any) => {
            return (
              <div key={index} className={[maincss['logouttop-voice__box'], slideIndex == item.id ? maincss['logouttop-slide-current'] : null ].join(' ')}>
                <p className={maincss['logouttop-voice__text']}>{item.title}</p>
                <p className={maincss['logouttop-voice__img']}><Image alt="" src={item.img} width="115" height="115" /></p>
                <p className={maincss['logouttop-voice__comment']}>{item.comment}</p>
                <p className={maincss['logouttop-voice__detail']}>{item.detail}</p>
              </div>
            )
          })}
      </Slider>
    );
  }

  export default VoiceSlider;