(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('RecommendDetailController',
        ["$scope",'$timeout','$modalInstance', 'bootstrapModal', 'recommendDetail', 'recommendResource', 'prefectureValue', '$q', '$window', '$modal', 'castGenreValue', 'birthplaceValue','$sce', 'urlSmallService',
            function($scope,$timeout,$modalInstance, bootstrapModal, recommendDetail, recommendResource, prefectureValue, $q, $window, $modal, castGenreValue, birthplaceValue,$sce, urlSmallService) {
                var ctrl = this;
                ctrl.cast = recommendDetail.cast;
                ctrl.client = recommendDetail.client;
                ctrl.job = recommendDetail.job;
                ctrl.recommend = recommendDetail.recommend;

                ctrl.logo = recommendDetail.logo;
                console.log('recommend =  ', ctrl.recommend);
                console.log(ctrl.recommend.others);
                ctrl.changeURLFile = function ( urlFile) {
                    if(urlFile){
                        var fileSplitArr = urlFile.split('/');
                        return  fileSplitArr[0] + '/' + ctrl.job.obfuscatedJobId + '/' + fileSplitArr[2] + '/' + fileSplitArr[3];
                    }
                    return null;
                };

                ctrl.statusText = {
                    0: "未判定",
                    1: "指名済",
                    2: "見送り"
                };

                ctrl.reasonText = {
                    1: "予算が合わない",
                    2: "期間が合わない",
                    3: "イメージが合わない",
                    4: "その他"
                };

                ctrl.recommend.video = ctrl.changeURLFile(ctrl.recommend.video);
                var moviePass = "/uploaded/" + ctrl.recommend.video;
                ctrl.moviePass = $sce.trustAsResourceUrl(moviePass);
                ctrl.isMovie = ctrl.recommend.video;
                ctrl.recommend.image1 = ctrl.changeURLFile(ctrl.recommend.image1);
                ctrl.recommend.image2 = ctrl.changeURLFile(ctrl.recommend.image2);
                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }

                ctrl.profile = function (urlCode) {
                    if(urlCode != null){
                        $window.open("/castlist/" + urlCode, "_blank");
                    }
                };

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                };

                ctrl.redirect = function (videoUrl) {
                    $window.open(videoUrl, '_blank');
                };
            }]);
})();
