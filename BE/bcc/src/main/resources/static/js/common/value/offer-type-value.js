(function(){
    'use strict';

    var app = angular.module('BijinApp');
        app.factory('adminOfferTypeValueResource', ['$resource', function($resource) {
            return $resource('/admin/api/offer-type-list');
        }])
        .factory('enterpriseOfferTypeValueResource', ['$resource', function($resource) {
            return $resource('/enterprise/api/offer-type-list');
        }])
        .factory('clientOfferTypeValueResource', ['$resource', function($resource) {
            return $resource('/client/api/offer-type-list');
        }])
        .factory('castOfferTypeValueResource', ['$resource', function($resource) {
            return $resource('/cast/api/offer-type-list');
        }]);


})();