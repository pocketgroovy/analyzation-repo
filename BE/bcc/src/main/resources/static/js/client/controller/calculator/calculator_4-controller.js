(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('Calculator4Controller', ['$scope', 'blockUI', '$sessionStorage', 'calculatorResource','errorHandler',
        function ($scope, blockUI, $sessionStorage, calculatorResource, errorHandler) {
            var ctrl = this;
            ctrl.$storage = $sessionStorage;
            ctrl.wikiInfo = JSON.parse(sessionStorage.wikiInfo);
            ctrl.genreText = sessionStorage.getItem('genreText');

            ctrl.age = "___";
            ctrl.birthDateFormatJP = null;
            ctrl.name = "";
            ctrl.twitterName = "";
            ctrl.instagramName = "";
            ctrl.youtubeName = "";

            if (ctrl.wikiInfo) {
                if (ctrl.wikiInfo.birthDate) {
                    ctrl.birthdate = new Date(new Date(ctrl.wikiInfo.birthDate).toLocaleString('ja-JP', {timeZone: 'Japan'}));
                    ctrl.age = Math.abs(new Date(new Date().getTime() - ctrl.wikiInfo.birthDate).getFullYear() - 1970);
                    ctrl.birthDateFormatJP = ctrl.birthdate.getFullYear() + "年" + (ctrl.birthdate.getMonth() + 1) + "月" + (ctrl.birthdate.getDate()) + "日";
                } else {
                    ctrl.birthDateFormatJP = "___年___月___日";
                }
                ctrl.name = decodeURIComponent(ctrl.wikiInfo.wikiLink.replace("https://ja.wikipedia.org/wiki/", ""));
                ctrl.twitterName = ctrl.wikiInfo.twitterLabel;
                ctrl.youtubeName = ctrl.wikiInfo.youtubeLabel;
                ctrl.instagramName = ctrl.wikiInfo.instaLabel;
            }

            ctrl.redirectPage = function (isAccept){
                if(isAccept){
                    calculatorResource.updateInstagramFollow({id: ctrl.wikiInfo.id, follow: ctrl.wikiInfo.instaFollow},function (data) {
                        location.pathname = 'calculator/6';
                    })

                }else{
                    location.pathname = 'calculator/5';
                }
            }

        }
    ]);
})();