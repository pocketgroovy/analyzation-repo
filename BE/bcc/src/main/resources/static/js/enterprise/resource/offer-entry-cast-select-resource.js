(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerEntryCastSelectResource', ['$resource', function ($resource) {
        return $resource('/enterprise/api/entry/cast/select/:id', { id: '@id' }, {
            getListPage: { method: 'GET', url: '/enterprise/api/entry/cast/select/:jobId' },
            getCastDetail: { method: 'GET', url: '/enterprise/api/offer/entry/cast/detail/:id' },
            getSuggestionListPage: { method: 'GET', url: '/enterprise/api/entry/cast-recommend/select/:jobId' },
        });
    }])
})();
