(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('subscriberResource', ['$resource', function($resource) {
        return $resource('/client/api/subscriber/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/subscriber/:number/:size' },
            getSubscriberAddFee: { method:'GET', isArray: true ,url:'/client/api/settlement/subscriber/addfee/:id/:jobType' },
            updateCandidateFlag: {
                method:'PUT',
                url:'/client/api/subscriber/update/candidateFlag',
                transformRequest: function (data) {
                    var formData = new FormData();
                    var editData = angular.copy(data);
                    var type = "application/json";
                    formData.append("subscribers", new Blob([angular.toJson(editData)], {type: type}));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            changeOfferStatus:{
                method:'POST',
                url:'/client/api/offer/:id',
                id:'@id',
            }
        });
    }]);
})();