(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('Calculator5Controller', ['$scope', 'blockUI', 'calculatorResource', 'errorHandler',
        function ($scope, blockUI, calculatorResource, errorHandler) {
            var ctrl = this;
            var numberOfYears = (new Date()).getYear() + 1;
            ctrl.error = false;
            ctrl.years = $.map($(Array(numberOfYears)), function (val, i) { return (i + 1900); });
            ctrl.months = $.map($(Array(12)), function (val, i) { return i + 1; });
            ctrl.days = $.map($(Array(31)), function (val, i) { return i + 1; });
            ctrl.genreWikiValue = [];
            ctrl.wikiInfo = JSON.parse(sessionStorage.wikiInfo);
            ctrl.birthdate = new Date(new Date(ctrl.wikiInfo.birthDate).toLocaleString('ja-JP', {timeZone: 'Japan'}));
            ctrl.year = ctrl.wikiInfo.birthDate ? ctrl.birthdate.getFullYear() : null;
            ctrl.month = ctrl.wikiInfo.birthDate ? ctrl.birthdate.getMonth() + 1 : null;
            ctrl.day = ctrl.wikiInfo.birthDate ? ctrl.birthdate.getDate() : null;

            calculatorResource.getGenreScoreList(function (data) {
                ctrl.genreWikiValue = data.genreScoreList;
            })

            ctrl.updateWikiCast = function () {
                ctrl.wikiCastUpdate = {
                    id: ctrl.wikiInfo.id,
                    birthDate: ctrl.year && ctrl.month && ctrl.day ? ctrl.year + '/' + ctrl.month + '/' + ctrl.day : null,
                    genreId: ctrl.wikiInfo.genreId,
                    twitterLink: ctrl.wikiInfo.twitterLink,
                    instaLink: ctrl.wikiInfo.instaLink,
                    youtubeLink: ctrl.wikiInfo.youtubeLink,
                    instagramFollowerCount : ctrl.wikiInfo.instaFollow
                }
                calculatorResource.updateWikiCast({wikiCastUpdate: ctrl.wikiCastUpdate}, function (data) {
                    location.pathname = 'calculator/6';
                }, function (err) {
                    errorHandler.handle(err);
                })
            }
        }
    ]);
})();