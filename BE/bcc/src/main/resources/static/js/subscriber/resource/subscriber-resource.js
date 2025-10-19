(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('subscriberResource', ['$resource', function($resource) {
        return $resource('/subscriber/api/job/:id', { id:'@id' }, {
            getContents: { method:'GET', url:'/subscriber/api/job/:jobId' },
            saveCandidateDetail: {
                transformRequest: function (data) {
                    var formData = new FormData();
                    formData.append("subscriberId", data.subscriberId);
                    formData.append("offerId", data.offerId);
                    formData.append("externalCheckFlg", data.externalCheckFlg);
                    formData.append("candidateId", data.candidateId);
                    formData.append("_csrf", data.csrf);
                    return formData;
                },
                headers: { 'Content-Type': undefined },
                method:'POST',
                url:'/subscriber/api/candidateDetail/save'
            }
        });
    }]);
})();