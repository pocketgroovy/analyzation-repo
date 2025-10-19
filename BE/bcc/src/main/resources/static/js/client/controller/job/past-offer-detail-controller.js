(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PastOfferDetailController',
		['$scope', '$modalInstance', '$q', 'jd', 'clientOfferTypeValueResource',
		function($scope, $modalInstance, $q, jd, clientOfferTypeValueResource) {
            var ctrl = this;
            ctrl.detail = jd;

            // hblab add 01/04/2021
            var offerTypeValue = {};
            clientOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021

            ctrl.offerTypeValue = offerTypeValue;

            //依頼したいこと
            ctrl.getOfferTypeLabel = function(key) {
                return offerTypeValue[key];
            }

            // 閉じる
            ctrl.close = function () {
                $modalInstance.close();
            }
        }
    ]);
})();