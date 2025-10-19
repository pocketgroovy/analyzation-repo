(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerNominationResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/offer/:id', { id:'@id' }, {
            getListPage: { method:'GET', url:'/enterprise/api/offer/nomination' },
            getofferCastInfo: { method:'GET', url:'/enterprise/api/offer/nomination/detail/cast/:jobId/:userId' },
            hasTaxCode: { method: 'GET', url: '/enterprise/api/has-tax-code/' },
            updateStatus: {
                method:'POST',
                url:'/enterprise/api/offer/nomination/status/:id',
                id:'@id',
                params: {
                    status: '@status'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }])
})();
