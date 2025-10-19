$(function () {
	$('#cast .btn.more').click(function () {
		showMore(this, $("#cast_list"));
	});
});

function showMore(btn, $target) {

	$show_num = 6;
	$duration = 1000;
	if ($(btn).hasClass("close")) {

		/* closeボタンになっている場合 */
		
		/* 表示している要素を規定数非表示 */
		var next = $("li:visible:gt(" + ( $show_num - 1 ) + ")",$target);
		$(".item", $(next)).fadeOut({
			duration: $duration,
			queue: false
		});
		$.when(
			next.slideUp({
				duration: $duration,
				queue: false
			})
		).done(function() {
			$(btn).text("more").removeClass("close");
		});
		
	} else {

		/* moreボタンになっている場合 */
		
		/* 表示していない要素を規定数表示 */
		var next = $("li:not(:visible):lt(" + $show_num + ")",$target);
		$(".item", $(next)).fadeIn({
			duration: $duration,
			queue: false
		});
		$.when(
			next.slideDown({
				duration: $duration,
				queue: false
			}).css("display","inline-block")
		).done(function() {
			$(btn).text("close").addClass("close");
		});
	}

}
