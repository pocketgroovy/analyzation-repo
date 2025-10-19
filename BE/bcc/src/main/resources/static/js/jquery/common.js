function tabletLayout() {
  if( window.matchMedia("(min-width: 481px) and (max-width: 2000px)").matches ){
    $("meta[name='viewport']").attr('content',
        'width=1040,user-scalable=yes'
    );
  }
}

function sideMenu() {
  var headerHeight = 44;
  var navSideHeight = $(window).height() - headerHeight + 100;
  $('.nav__side').css('height', navSideHeight + 'px');
  $('.nav__side--inner').css('height', navSideHeight + 'px');
  $(document).on('click','#btn__humberger', function() {
    $('#nav__side').toggleClass('active');
    $(this).toggleClass('active');
    $('#overlay').toggleClass('active');
  });
  $(document).on('click','#overlay', function() {
    $(this).toggleClass('active');
    $('#btn__humberger').toggleClass('active');
    $('#nav__side').toggleClass('active');
  });
}


//slick.js
//function slickTrigger() {
//  $('.img__carousel--list').slick({
//    dots: true,
//    infinite: true,
//    speed: 300,
//    slidesToShow: 1,
//    adaptiveHeight: true,
//    autoplay: true,
//    autoplaySpeed: 5000
//  });
//
//}

function slickFixedPhrase() {
  $('.message__fixed--carousel').slick({
    dots: true,
    infinite: true,
    speed: 300,
    slidesToShow: 1,
    adaptiveHeight: true,
    autoplay: false
  });
}


//タブ
function tabCommon() {
	$(".tab__head--ul li a").on('click', function(e) {
		e.preventDefault();
		var target = $(this).attr('href');
		if (! $(target).length) {
			return false;
		}
		$('.tab', $(this).closest('.tab__head--ul')).removeClass('active');
		$(this).closest('.tab').addClass('active');
		$('.tab__content', $(target).closest('.tab__content--wrap')).removeClass('active');
		$(target).addClass('active');
	});
}


//サイドナビ
function sideMenu() {
  var headerHeight = 50;
  var navSideHeight = $(window).height() - headerHeight + 80;
  $('.nav__side').css('height', navSideHeight + 'px');
  $('.nav__side--inner').css('height', navSideHeight + 'px');
  $(document).on('click','.header__navi .menu', function() {
    $('#nav__side').toggleClass('active');
    $(this).toggleClass('active');
    $('#overlay').toggleClass('active');
  });
  $(document).on('click','#overlay', function() {
    $(this).toggleClass('active');
    $('.header__navi .menu').toggleClass('active');
    $('#nav__side').toggleClass('active');
  });
}



//画面読み込み時のローディング画像
$(window).load(function() {
  $('#loading-block').fadeOut(400);
});


//スクロールした時
$(window).scroll(function(){
  
});

//画面のサイズを変えた時
$(window).resize(function(){

  //tabletLayout();

  //sidemenu
  sideMenu();

});

$(".img__carousel").ready(function() {
	  //slick.js
//	  slickTrigger();
	  
	  //03
	  $('.img__carousel--list .img__block').imgLiquid({
	    fill: false
	  });
})

$(document).ready(function() {

  //tabletLayout();

  //タブ
	tabCommon();

  //imgLiquid
  $('.img__liquid').imgLiquid(); //CSSで高さを指定する必要あり
  
  $('a[href^="#"]').click(function(){
	    var speed = 300;
	    var href= $(this).attr("href");
	    var target = $(href === "#" || href === "" ? 'html' : href);
	    var position = target.offset().top;
	    $("html, body").animate({scrollTop:position}, speed, "swing");
	    return false;
	  });


	  var topBtn = $('.btn-top');    
	    topBtn.hide();
	    //スクロールが100に達したらボタン表示
	    $(window).scroll(function () {
	        if ($(this).scrollTop() > 200) {
	            topBtn.fadeIn();
	        } else {
	            topBtn.fadeOut();
	        }
	    });
	    //スクロールしてトップ
	    topBtn.click(function () {
	        $('body,html').animate({
	            scrollTop: 0
	        }, 500);
	        return false;
	    });

  //sidemenu
  sideMenu();

  //slick.js
//  slickTrigger();

  //03
//  $('.img__carousel--list .img__block').imgLiquid({
//    fill: false
//  });



  //
  $(document).on('click' , '.nav__head--ul li' , function() {
    $('.nav__head--ul li').removeClass('active');
    $(this).addClass('active');
  });

  //rateYo.js
  $("#rateYo").rateYo({
    rating: 0,
    fullStar: true
  });

  //ログインボタン
  $('#terms').click(function() {
    if ($(this).prop('checked') == false) {
      $('#btn__login').attr('disabled', 'disabled').addClass('disabled');
    } else {
      $('#btn__login').removeAttr('disabled').removeClass('disabled');
    }
  });


  //本登録プロフィール設定のメイン画像プレビュー
  $('#mainimg_input').change(
    function() {
      if ( !this.files.length ) {
          return;
      }

      var file = $(this).prop('files')[0];
      var fr = new FileReader();
      fr.onload = function() {
          $('#mainimg').attr('src', fr.result ).css('display','block');
          $('.img__liquid').imgLiquid();
      }
      fr.readAsDataURL(file);
    }
  );


  //宣材写真編集
  $('#wholeimg_input').change(
    function() {
      if ( !this.files.length ) {
          return;
      }

      var file = $(this).prop('files')[0];
      var fr = new FileReader();
      fr.onload = function() {
          $('#wholeimg').attr('src', fr.result ).css('display','block');
          $('.img__liquid').imgLiquid();
      }
      fr.readAsDataURL(file);
    }
  );

  $('#case1img_input').change(
    function() {
      if ( !this.files.length ) {
          return;
      }

      var file = $(this).prop('files')[0];
      var fr = new FileReader();
      fr.onload = function() {
          $('#case1img').attr('src', fr.result ).css('display','block');
          $('.img__liquid').imgLiquid();
      }
      fr.readAsDataURL(file);
    }
  );

  $('#case2img_input').change(
    function() {
      if ( !this.files.length ) {
          return;
      }

      var file = $(this).prop('files')[0];
      var fr = new FileReader();
      fr.onload = function() {
          $('#case2img').attr('src', fr.result ).css('display','block');
          $('.img__liquid').imgLiquid();
      }
      fr.readAsDataURL(file);
    }
  );


  


  
  

  



});

//iOS10でuser-scarableが効かないので。。
//複数指で拡大縮小が出来てしまうのを防ぐ
//document.addEventListener('touchstart', event => {
//  if (event.touches.length > 1) {
//    event.preventDefault();
//  }
//}, true);

//ダブルタップを防ぐ
//let lastTouch = 0;
//document.addEventListener('touchend', event => {
//  const now = window.performance.now();
//  if (now - lastTouch <= 500) {
//    event.preventDefault();
//  }
//  lastTouch = now;
//}, true);




