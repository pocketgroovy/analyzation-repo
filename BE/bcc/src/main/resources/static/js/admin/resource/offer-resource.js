(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('offerResource', ['$resource', function($resource) {
        return $resource('/admin/api/offer/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/offer/:number/:size' },
            updateStatus: {
                method:'PUT',
                url:'/admin/api/offer/:id',
                headers: { 'Content-Type': "application/json" }
            },
            updateStatusDecision: {
            	method:'PUT',
            	url:'/admin/api/offer/decision/:id',
            	id:'@id',
            	params: {
            		status: '@status'
            	},
                headers: { 'Content-Type': undefined }
            },
            outputCsv: { method:'GET', url:'/admin/api/offerCsv' },
            updateStatusBatch: {
                method:'PUT',
                url:'/admin/api/offer/updateStatusBatch',
                params: {
                    offerIds: '@offerIds',
                    status: '@status',
                    passLevel: '@passLevel',
                    discountNumbers: '@discountNumbers',
                    statusText: '@statusText',
                    genre: '@genre',
                    serviceCastFees: '@serviceCastFees'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();
