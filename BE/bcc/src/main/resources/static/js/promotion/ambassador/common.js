function tabletLayout() {
  if( window.matchMedia("(min-width: 768px)").matches ){
    $("meta[name='viewport']").attr('content',
        'width=1260,user-scalable=yes'
    );
  }
}




function sideNavHeight() {
  var windowHeight = $(window).height();
  var sideNav = $('.side-nav-inner');
  //if( window.matchMedia("(min-width: 1200px)").matches ){
    var sideNavHeight = windowHeight;
    sideNav.css('height', sideNavHeight + 80 + 'px');
  //}
}



function sideNavFixed() {
  $(window).on('load scroll', function(){
    var $sideNav = $('.side-nav');
    if( window.matchMedia("(min-width: 1200px)").matches ){
      if ($(window).scrollTop() > 136) {
        $sideNav.addClass('fixed');
      } else {
        $sideNav.removeClass('fixed');
      }
    } else {
      if ($(window).scrollTop() > 66) {
        $sideNav.addClass('fixed');
      } else {
        $sideNav.removeClass('fixed');
      }
    }
  });
}


function articleHeaderWidth() {
  var windowWidth = $(window).width();
  var articleHeaderWidth = 860;
  var restWidth = windowWidth - 1180;
  var adding = restWidth / 2;
  var addedWidth = articleHeaderWidth + adding;
  if( window.matchMedia("(min-width: 1200px)").matches ){
    $('.header-page-title').css('width', addedWidth + 'px');
  } else {
    $('.header-page-title').css('width', 'auto');
  }
}


function sideNavTrigger() {
  var btnHamburger = $('.btn-trigger');
  var sideNav = $('.side-nav');
  var overlay = $('.overlay');

  btnHamburger.on('click', function() {
    sideNav.toggleClass('active');
    $('.overlay').toggleClass('active');
  });
  overlay.on('click', function() {
    sideNav.toggleClass('active');
    $('.overlay').toggleClass('active');
  });

}


function pageTop() {
  var topBtn = $('#page-top');
  topBtn.hide();
  $(window).scroll(function() {
    if ($(this).scrollTop() > 100) {
      topBtn.fadeIn(200);
    } else {
      topBtn.fadeOut(200);
    }
  });
}




  function clipCopy() {
    // コピー対象の要素を取得
    var copytext = document.getElementById('copyText');
    // 使用端末を区別し、iOSとandroidで処理を分ける。
    if (navigator.userAgent.match(/ipad|ipod|iphone/i)) {
        // iphone用のコピー設定
        try {
            // iOSの場合、readOnlyではコピーできない(たぶん)ので、
            // readOnlyを外す
            copytext.readOnly = false;
            // ここから下が、iOS用でしか機能しない関数------
            var range = document.createRange();
            range.selectNode(copytext);
            window.getSelection().addRange(range);
            // ------------------------------------------
            document.execCommand("copy");
            // readOnlyに戻す
            copytext.readOnly = true;
            //alert("URLをコピーしました。");
            $('.copied').css('display', 'block');
            setTimeout(function(){
                $('.copied').fadeOut(300);
            },3000);
        } catch (e) {
            // エラーになった場合も、readOnlyに戻す
            copytext.readOnly = true;
            alert("このブラウザでは対応していません。");
        }
    } else {
        // iphone以外のコピー設定
        try {
            copytext.select();
            document.execCommand('copy');
            //alert("URLをコピーしました。");
            $('.copied').css('display', 'block');
            setTimeout(function(){
                $('.copied').fadeOut(300);
            },3000);
        } catch (e) {
            alert("このブラウザでは対応していません。");
        }
    }
};




//画面読み込み時のローディング画像
$(window).load(function() {
  //$('#loading-block').fadeOut(400);
});


//スクロールした時
$(window).scroll(function(){
  
});

//画面のサイズを変えた時
$(window).resize(function(){

  //location.reload();

  tabletLayout();

  sideNavHeight();

  sideNavFixed();

  articleHeaderWidth();

  //sideNavTrigger();


});


$(document).ready(function() {

  tabletLayout();

  sideNavHeight();

  sideNavFixed();

  articleHeaderWidth();

  sideNavTrigger();

  pageTop();



  //imgLiquid
  //$('.img-liquid').imgLiquid(); //CSSで高さを指定する必要あり



  //アンカーリンクスムーズ
  $('a[href^="#"]').click(function(){
    var speed = 300;
    var href= $(this).attr("href");
    var target = $(href === "#" || href === "" ? 'html' : href);
    var position = target.offset().top;
    $("html, body").animate({scrollTop:position}, speed, "swing");
    return false;
  });







  



});

// //iOS10でuser-scarableが効かないので。。
// //複数指で拡大縮小が出来てしまうのを防ぐ
// document.addEventListener('touchstart', event => {
//   if (event.touches.length > 1) {
//     event.preventDefault();
//   }
// }, true);

// //ダブルタップを防ぐ
// let lastTouch = 0;
// document.addEventListener('touchend', event => {
//   const now = window.performance.now();
//   if (now - lastTouch <= 500) {
//     event.preventDefault();
//   }
//   lastTouch = now;
// }, true);




