
window.onload = function () {
    $(function () {
        $('.img-delay').each(function () {
            $(this).attr("src", $(this).attr("data-img"));
        })
    })
};