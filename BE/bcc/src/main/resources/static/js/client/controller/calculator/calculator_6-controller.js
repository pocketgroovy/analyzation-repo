(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('Calculator6Controller', ['$scope', 'blockUI', 'calculatorResource', 'errorHandler', '$sessionStorage',
        function ($scope, blockUI, calculatorResource, errorHandler, $sessionStorage) {
            var ctrl = this;

            ctrl.$storage = $sessionStorage;
            ctrl.ggid = sessionStorage.getItem('id');
            ctrl.wikiInfo = JSON.parse(sessionStorage.wikiInfo);
            ctrl.wkid = ctrl.wikiInfo.id;

            calculatorResource.getCastRank({ggid: ctrl.ggid, wkid: ctrl.wkid}, function (data) {
                ctrl.rank = data.rank;
                ctrl.wikiInfo = data.castInfo;
                if(ctrl.wikiInfo.wikiLink === '99'){
                    ctrl.wikiName = data.name;
                }else{
                    ctrl.wikiName = decodeURIComponent(ctrl.wikiInfo.wikiLink.replace("https://ja.wikipedia.org/wiki/", ""));
                }

                ctrl.age = data.age;
                ctrl.genreText = data.genreText
                if (ctrl.wikiInfo.birthDate) {
                    ctrl.birthdate = new Date(new Date(ctrl.wikiInfo.birthDate).toLocaleString('ja-JP', {timeZone: 'Japan'}));
                    ctrl.birthDateFormatJP = ctrl.birthdate.getFullYear() + "年" + (ctrl.birthdate.getMonth() + 1) + "月" + (ctrl.birthdate.getDate()) + "日";
                } else {
                    ctrl.birthDateFormatJP = "___年___月___日";
                }
                ctrl.twitterFollowFomat = new Intl.NumberFormat('de-DE').format(ctrl.wikiInfo.twitterFollow);
                ctrl.instaFollowFomat = new Intl.NumberFormat('de-DE').format(ctrl.wikiInfo.instaFollow);
                ctrl.youtubeFollowFomat = new Intl.NumberFormat('de-DE').format(ctrl.wikiInfo.youtubeFollow);
                sessionStorage.setItem('wikiInfo', JSON.stringify(ctrl.wikiInfo));
            }, function (err) {
                errorHandler.handle(err);
            })

        }
    ]);
})();