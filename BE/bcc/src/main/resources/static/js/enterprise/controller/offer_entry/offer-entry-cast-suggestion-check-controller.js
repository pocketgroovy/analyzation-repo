(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('OfferEntryCastSuggestionCheckController',
        ['$scope', '$modal', '$modalInstance', 'cast', 'job', 'jobPrefectureUtil', 'castRecommend', 'offerTypeValue', 'urlSmallService', 'castDetail', '$sce', '$window',
            function ($scope, $modal, $modalInstance, cast, job, jobPrefectureUtil, castRecommend, offerTypeValue, urlSmallService, castDetail, $sce, $window) {
                let ctrl = this;

                ctrl.cast = cast;
                ctrl.job = job;
                ctrl.offerTypeValues = offerTypeValue;
                ctrl.castDetail = castDetail.cast;
                ctrl.jobDetail = castDetail.job;
                ctrl.clientDetail = castDetail.client;
                ctrl.logo = castDetail.logo;

                ctrl.changeURLFile = function (urlFile) {
                    if(urlFile){
                        var fileSplitArr = urlFile.split('/');
                        return  fileSplitArr[0] + '/' + ctrl.jobDetail.obfuscatedJobId + '/' + fileSplitArr[2] + '/' + fileSplitArr[3];
                    }
                    return null;
                };

                ctrl.recommend = castRecommend;
                ctrl.moviePass = moviePass;

                ctrl.recommend.image1 = ctrl.changeURLFile(ctrl.recommend.image1);
                ctrl.recommend.image2 = ctrl.changeURLFile(ctrl.recommend.image2);    
                ctrl.recommend.video = ctrl.changeURLFile(ctrl.recommend.video);
                var moviePass = "/uploaded/" + ctrl.recommend.video;
                ctrl.moviePass = $sce.trustAsResourceUrl(moviePass);


                ctrl.getWorkPrefectures = function(workPrefectureId) {
                    var text = "";
                    if (workPrefectureId) {
                        text = jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
                    }
                    return text;
                };
                
                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                };
                
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                };

                ctrl.getCastStatus = function (cast) {
                    return cast.castRecommendStatus
                }

                ctrl.getCastStatusName = function (cast) {
                    const status = cast.castRecommendStatus
                    switch (status) {
                        case 0: return '未判定'
                        case 1: return '指名済'
                        case 2: return '見送り'
                        default: return ''
                    }
                }

                ctrl.getProposalReason = function (cast) {
                    const reasonId = cast.reasonSendingProposal
                    switch (reasonId) {
                        case 1: return '予算が合わない'
                        case 2: return '期間が合わない'
                        case 3: return 'イメージが合わない'
                        case 4: return 'その他'
                        default: return null
                    }
                }

                ctrl.getProposalDetail = function (cast) {
                    return cast.detailedReason
                }

                ctrl.redirect = function (videoUrl) {
                    $window.open(videoUrl, '_blank');
                };
    }]);
})();
