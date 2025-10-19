// JavaScript Document

jQuery(function ($) {
    

    //page top
    $(window).on('scroll', function () {
        if($(this).scrollTop() > 300) {
            $('.scroller').stop().fadeIn();
        } else {
            $('.scroller').stop().fadeOut();
        }
    });
    
    
    //スムーススクロール
    $('a[href^="#"]').click(function () {
        var href = $(this).attr("href"),
            target = $(href === "#" || href === "" ? 'html' : href);
        target.velocity("scroll", { duration: 1500, easing: "ease" });
        return false;
    });

    
    //URLをコピー
    $('#js-copy').on('click', function(){
        let text = $('#js-copy-target').text();
        let $textarea = $('<textarea></textarea>');
        $textarea.text(text);
        $(this).append($textarea);
        $textarea.select();
        document.execCommand('copy');
        $textarea.remove();
        $('#copy_message').show().delay(2000).fadeOut(400);
    });

    //高さをそろえる
    $('.matchHeight_1').matchHeight({byRow: true,});
    $('.matchHeight_2').matchHeight({byRow: true,});
    $('.matchHeight_3').matchHeight({byRow: true,});
    
    
    // object-fit IE対応
    objectFitImages('img.fit_img');
    

});






