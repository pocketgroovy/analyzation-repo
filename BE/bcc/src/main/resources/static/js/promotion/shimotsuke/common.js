$(function () {
	/*	var topBtn = $('.btn.pagetop');
	    topBtn.hide();
	    //スクロールが100に達したらボタン表示
	    $(window).scroll(function () {
	        if ($(this).scrollTop() > 100) {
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
	    });*/


	// #page-top a以外のページ内リンクをクリックした場合に処理
	$('a[href^=#]').click(function () {
		// スクロールの速度
		var speed = 700; // ミリ秒
		// アンカーの値を取得
		var href = $(this).attr("href");

		// 移動先を取得
		var target = $(href == "#" || href == "" ? 'html' : href);
		// 移動先を数値で取得
		var position = target.offset().top;
		// 補正
		switch (href) {
			case "#about":
				position -= $('header').height();
				break;
		}

		// スムーススクロール
		$('body,html').animate({
			scrollTop: position
		}, speed, 'swing');
		return false;
	});

	var $duration = 500;
	$('#menu').click(function () {

		$(this).toggleClass("active");
		if (0 < $("#header .menu:visible").length) {
			$("#header .menu").fadeOut({
				duration: $duration,
				queue: false
			});
		} else {
			$("#header .menu").fadeIn({
				duration: $duration,
				queue: false
			});
		}

	});


	// 初期化
	initSlider(window.innerWidth);

	// リサイズ完了時
	var timer = false;
	var tmpW = 0;
	$(window).resize(function () {
		var w = window.innerWidth;
		if (w != tmpW) {
			tmpW = w;
			if (w < 768) {
				$("#header .menu").hide();
				$("#menu").removeClass("active");
			} else {
				$("#header .menu").css("display", "inline-block");
				$("#menu").addClass("active");
			}
		}
		if (timer !== false) {
			clearTimeout(timer);
		}
		timer = setTimeout(function () {
			initSlider(window.innerWidth);
		}, 200);
	});
});

function initSlider(wWidth) {
	// 初期化状況：ture初期化済/false未初期化
	var initialised = 0 < $(".slick-initialized").length;

	// slider
	var $jsSlider = $('.js_slider');

	if (initialised == false) {
		// 初期化が済んでいない場合
		// SP幅ならsliderを設定する
		if (wWidth < 768) {
			$jsSlider.slick({
				infinite: true,
				slidesToShow: 1,
				variableWidth: true,
				swipeToSlide: true,
				autoplay: false,
				cssEase: 'linear',
				autoplaySpeed: 3000,
				centerMode: true
			});
		}
	} else {
		// 初期化が済んでいる場合
		// SP幅なら何もしない
		// PC幅ならsliderを解除する
		if (767 < wWidth) {
			$jsSlider.slick('unslick');
		}
	}
}
