(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('calculatorResource', ['$resource', function ($resource) {
        return $resource('/calculator/api/wiki/search', {castName: '@castName', isGroup : '@isGroup'}, {
            getWikiLink: {
                method: 'GET', url: '/calculator/api/wiki/getlink', params: {
                    id: "@id",
                    searchKey: "@searchKey"
                },
            },
            getCastRank: {
                method: 'GET', url: '/calculator/api/cast/rank', params: {
                    ggid: "@ggid",
                    wkid: "@wkid"
                },
            },
            wikiAccept: {
                method:'POST',
                url:'/calculator/api/wiki/accept',
                transformRequest: function (data) {
                    var formData = new FormData();


                    formData.append("id",new Blob([angular.toJson(data.id)], {type: "application/json"}));
                    formData.append("searchKey",data.searchKey);

                    // フォーム入力データ準備
                    // formData.append("template", new Blob([angular.toJson(data)], {type: "application/json"}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            wikiUpdate: {
                method:'POST',
                url:'/calculator/api/wiki/update',
                transformRequest: function (data) {
                    var formData = new FormData();

                    formData.append("wikiUrl", data.wikiUrl);
                    formData.append("id",new Blob([angular.toJson(data.id)], {type: "application/json"}));
                    formData.append("searchKey", data.searchKey);

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            wikiUpdateWithoutLink: {
                method:'POST',
                url:'/calculator/api/wiki/update-without-link',
                transformRequest: function (data) {
                    var formData = new FormData();

                    formData.append("id",new Blob([angular.toJson(data.id)], {type: "application/json"}));
                    formData.append("searchKey", data.searchKey);

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            getGenreScoreList: {
                method:'GET',
                url:'/calculator/api/genre-score/list'
            },
            updateWikiCast: {
                method:'POST',
                url:'/calculator/api/wiki/cast-update',
                transformRequest: function (data) {
                    var formData = new FormData();

                    formData.append("wikiCastUpdate",new Blob([angular.toJson(data.wikiCastUpdate)], {type: "application/json"}));

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            updateInstagramFollow: {
                method:'POST',
                url:'/calculator/api/wiki/updateInstaGramFollow',
                transformRequest: function (data) {
                    var formData = new FormData();

                    formData.append("id",new Blob([angular.toJson(data.id)], {type: "application/json"}));
                    formData.append("follow",new Blob([angular.toJson(data.follow)], {type: "application/json"}));

                    return formData;
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();