(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('increaseRemunerationResource', ['$resource', function($resource) {
        return $resource('/admin/api/increaseRemuneration/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/admin/api/increaseRemuneration/:number/:size' },
            updateFee: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/increaseRemuneration/editfee/:id', 
                id:'@id', 
                transformRequest: function (data) {
                    var formData = new FormData();

                    var editData = angular.copy(data);
                    formData.append("addFee", new Blob( [angular.toJson(editData)], {type : "application/json"}));

                    return formData;
                }, 
                headers: { 'Content-Type': undefined }
            },
            cancel: {
                method:'POST', 
                isArray:false, 
                url:'/admin/api/increaseRemuneration/cancel/:id',
                id:'@id',  
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();